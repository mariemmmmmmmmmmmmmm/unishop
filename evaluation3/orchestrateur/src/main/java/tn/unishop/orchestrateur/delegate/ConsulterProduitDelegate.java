package tn.unishop.orchestrateur.delegate;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.camunda.bpm.engine.delegate.DelegateExecution;
import org.camunda.bpm.engine.delegate.JavaDelegate;
import org.springframework.stereotype.Component;
import tn.unishop.orchestrateur.client.HttpResult;
import tn.unishop.orchestrateur.client.UniShopClient;
import java.io.IOException;

/** Service Task « Consulter le produit » : GET /api/produits/{id}. */
@Component("consulterProduitDelegate")
public class ConsulterProduitDelegate implements JavaDelegate {
    private static final ObjectMapper MAPPER = new ObjectMapper();

    private final UniShopClient client;

    public ConsulterProduitDelegate(UniShopClient client) { this.client = client; }

    @Override
    public void execute(DelegateExecution execution) {
        int produitId = ((Number) execution.getVariable("produitId")).intValue();
        int quantite = ((Number) execution.getVariable("quantite")).intValue();
        try {
            HttpResult r = client.get("/produits/" + produitId);
            execution.setVariable("produitHttpStatus", r.status());
            if (r.status() == 200) {
                JsonNode produit = MAPPER.readTree(r.body());
                int stock = produit.path("stock").asInt();
                boolean disponible = stock >= quantite;
                execution.setVariable("produitNom", produit.path("nom").asText());
                execution.setVariable("stockDisponible", stock);
                execution.setVariable("produitDisponible", disponible);
                if (!disponible) {
                    execution.setVariable("messageErreur",
                            "Stock insuffisant : " + stock + " disponible(s), " + quantite + " demande(s).");
                }
            } else {
                execution.setVariable("produitDisponible", false);
                execution.setVariable("messageErreur", messageDepuis(r));
            }
        } catch (IOException e) {
            execution.setVariable("produitHttpStatus", 0);
            execution.setVariable("produitDisponible", false);
            execution.setVariable("messageErreur", "UniShop injoignable : " + e.getMessage());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            execution.setVariable("produitHttpStatus", 0);
            execution.setVariable("produitDisponible", false);
            execution.setVariable("messageErreur", "Appel interrompu.");
        }
    }

    static String messageDepuis(HttpResult r) {
        try {
            JsonNode json = MAPPER.readTree(r.body());
            if (json.hasNonNull("erreur")) return json.get("erreur").asText();
        } catch (IOException ignored) { }
        return "Reponse HTTP " + r.status();
    }
}
