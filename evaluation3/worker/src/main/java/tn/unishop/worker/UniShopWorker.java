package tn.unishop.worker;

import org.camunda.bpm.client.ExternalTaskClient;
import org.camunda.bpm.client.task.ExternalTask;
import org.camunda.bpm.client.task.ExternalTaskService;

import java.util.HashMap;
import java.util.Map;

/**
 * Worker Java (External Task Client Camunda 7).
 * Il s'abonne à 3 topics, appelle l'API REST UniShop et rend le résultat à Camunda.
 *
 * Règle de traduction des erreurs :
 *  - erreur MÉTIER (404, 400, 409)  -> handleBpmnError : le processus suit une branche prévue dans le BPMN
 *  - erreur TECHNIQUE (réseau, 5xx) -> handleFailure   : nouvelle tentative, puis incident dans Cockpit
 */
public class UniShopWorker {

    static final String CAMUNDA = System.getProperty("camunda.url", "http://localhost:8082/engine-rest");
    static final String UNISHOP = System.getProperty("unishop.url", "http://localhost:8081/UniShop/api");
    static final int MAX_TENTATIVES = 3;
    static final long DELAI_RETRY_MS = 5000;
    static final long VERROU_MS = 20000;

    private final ApiUniShop api = new ApiUniShop(UNISHOP);

    public static void main(String[] args) {
        UniShopWorker w = new UniShopWorker();
        ExternalTaskClient client = ExternalTaskClient.create()
                .baseUrl(CAMUNDA)
                .asyncResponseTimeout(10_000)
                .build();

        client.subscribe("recuperer-produit").lockDuration(VERROU_MS).handler(w::recupererProduit).open();
        client.subscribe("creer-commande").lockDuration(VERROU_MS).handler(w::creerCommande).open();
        client.subscribe("consulter-commande").lockDuration(VERROU_MS).handler(w::consulterCommande).open();

        System.out.println("[Worker] Démarré. Camunda = " + CAMUNDA + " | UniShop = " + UNISHOP);
        System.out.println("[Worker] Topics : recuperer-produit, creer-commande, consulter-commande");
    }

    // ---------- Topic 1 : recuperer-produit ----------
    void recupererProduit(ExternalTask task, ExternalTaskService service) {
        try {
            int produitId = entier(task, "produitId");
            int quantite = entier(task, "quantite");
            System.out.println("[recuperer-produit] instance=" + task.getProcessInstanceId() + " produitId=" + produitId + " quantite=" + quantite);

            ApiUniShop.Reponse r = api.getProduit(produitId);
            System.out.println("[recuperer-produit] GET /api/produits/" + produitId + " -> HTTP " + r.status());

            if (r.status() == 404 || r.status() == 400) {
                service.handleBpmnError(task, "PRODUIT_INTROUVABLE", r.message());
                return;
            }
            if (!r.ok()) { echecTechnique(task, service, "API UniShop : " + r.message()); return; }

            int stock = r.corps().get("stock").asInt();
            Map<String, Object> vars = new HashMap<>();
            vars.put("stockSuffisant", stock >= quantite);   // la décision métier finale reste à l'API (POST)
            vars.put("stockDisponible", stock);
            vars.put("nomProduit", r.corps().get("nom").asText());
            System.out.println("[recuperer-produit] stock=" + stock + " -> stockSuffisant=" + (stock >= quantite));
            service.complete(task, vars);
        } catch (Exception e) {
            echecTechnique(task, service, e.toString());
        }
    }

    // ---------- Topic 2 : creer-commande ----------
    void creerCommande(ExternalTask task, ExternalTaskService service) {
        try {
            String nom = task.getVariable("nom");
            String email = task.getVariable("email");
            int produitId = entier(task, "produitId");
            int quantite = entier(task, "quantite");
            System.out.println("[creer-commande] instance=" + task.getProcessInstanceId() + " client=" + nom);

            ApiUniShop.Reponse r = api.creerCommande(nom, email, produitId, quantite);
            System.out.println("[creer-commande] POST /api/commandes -> HTTP " + r.status());

            if (r.status() == 400 || r.status() == 404 || r.status() == 409) {
                // Validation, produit absent ou conflit de stock : refus métier, pas une panne.
                service.handleBpmnError(task, "COMMANDE_REFUSEE", r.message());
                return;
            }
            if (!r.ok()) { echecTechnique(task, service, "API UniShop : " + r.message()); return; }

            Map<String, Object> vars = new HashMap<>();
            vars.put("commandeId", r.corps().get("id").asInt());
            vars.put("montantTotal", r.corps().get("montantTotal").asDouble());
            System.out.println("[creer-commande] commandeId=" + r.corps().get("id").asInt());
            service.complete(task, vars);
        } catch (Exception e) {
            echecTechnique(task, service, e.toString());
        }
    }

    // ---------- Topic 3 : consulter-commande ----------
    void consulterCommande(ExternalTask task, ExternalTaskService service) {
        try {
            int commandeId = entier(task, "commandeId");
            ApiUniShop.Reponse r = api.getCommande(commandeId);
            System.out.println("[consulter-commande] GET /api/commandes/" + commandeId + " -> HTTP " + r.status());
            if (!r.ok()) { echecTechnique(task, service, "API UniShop : " + r.message()); return; }

            Map<String, Object> vars = new HashMap<>();
            vars.put("statutCommande", r.corps().get("statut").asText());
            vars.put("montantTotal", r.corps().get("montantTotal").asDouble());
            System.out.println("[consulter-commande] statut=" + r.corps().get("statut").asText());
            service.complete(task, vars);
        } catch (Exception e) {
            echecTechnique(task, service, e.toString());
        }
    }

    // ---------- Utilitaires ----------
    /** Lit une variable entière (Camunda peut la renvoyer en Integer, Long ou String). */
    private static int entier(ExternalTask task, String nom) {
        Object v = task.getVariable(nom);
        if (v == null) throw new IllegalArgumentException("Variable de processus manquante : " + nom);
        return (v instanceof Number n) ? n.intValue() : Integer.parseInt(v.toString().trim());
    }

    /** Panne technique : on retente MAX_TENTATIVES fois, puis Camunda crée un incident visible dans Cockpit. */
    private static void echecTechnique(ExternalTask task, ExternalTaskService service, String detail) {
        int restantes = (task.getRetries() == null) ? MAX_TENTATIVES : task.getRetries() - 1;
        System.out.println("[ECHEC] " + task.getTopicName() + " : " + detail + " | tentatives restantes = " + Math.max(restantes, 0));
        service.handleFailure(task, "Échec technique : " + task.getTopicName(), detail, restantes, DELAI_RETRY_MS);
    }
}
