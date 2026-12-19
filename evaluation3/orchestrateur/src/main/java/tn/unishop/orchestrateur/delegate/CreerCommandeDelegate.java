package tn.unishop.orchestrateur.delegate;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.camunda.bpm.engine.delegate.DelegateExecution;
import org.camunda.bpm.engine.delegate.JavaDelegate;
import org.springframework.stereotype.Component;
import tn.unishop.orchestrateur.client.HttpResult;
import tn.unishop.orchestrateur.client.UniShopClient;
import java.io.IOException;

/** Service Task « Creer la commande » : POST /api/commandes. */
@Component("creerCommandeDelegate")
public class CreerCommandeDelegate implements JavaDelegate {
    private static final ObjectMapper MAPPER = new ObjectMapper();

    private final UniShopClient client;

    public CreerCommandeDelegate(UniShopClient client) { this.client = client; }

    @Override
    public void execute(DelegateExecution execution) {
        ObjectNode corps = MAPPER.createObjectNode();
        corps.put("nom", (String) execution.getVariable("nom"));
        corps.put("email", (String) execution.getVariable("email"));
        corps.put("produitId", ((Number) execution.getVariable("produitId")).intValue());
        corps.put("quantite", ((Number) execution.getVariable("quantite")).intValue());
        try {
            HttpResult r = client.post("/commandes", corps.toString());
            execution.setVariable("commandeHttpStatus", r.status());
            if (r.status() == 201) {
                JsonNode commande = MAPPER.readTree(r.body());
                execution.setVariable("commandeCreee", true);
                execution.setVariable("commandeId", commande.path("id").asInt());
                execution.setVariable("montantTotal", commande.path("montantTotal").asText());
            } else {
                execution.setVariable("commandeCreee", false);
                execution.setVariable("messageErreur", ConsulterProduitDelegate.messageDepuis(r));
            }
        } catch (IOException | InterruptedException e) {
            if (e instanceof InterruptedException) Thread.currentThread().interrupt();
            // Reponse inconnue : on ne relance JAMAIS le POST automatiquement (risque de doublon).
            execution.setVariable("commandeHttpStatus", 0);
            execution.setVariable("commandeCreee", false);
            execution.setVariable("statutIncertain", true);
            execution.setVariable("messageErreur",
                    "Reponse inconnue d'UniShop : verifier GET /api/commandes avant toute nouvelle tentative.");
        }
    }
}
