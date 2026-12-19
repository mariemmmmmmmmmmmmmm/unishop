package tn.unishop.orchestrateur.delegate;

import org.camunda.bpm.engine.delegate.DelegateExecution;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.unishop.orchestrateur.client.HttpResult;
import tn.unishop.orchestrateur.client.UniShopClient;
import java.io.IOException;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ConsulterProduitDelegateTest {
    @Mock UniShopClient client;
    @Mock DelegateExecution execution;

    private ConsulterProduitDelegate delegate() { return new ConsulterProduitDelegate(client); }

    private void demande(int produitId, int quantite) {
        when(execution.getVariable("produitId")).thenReturn(produitId);
        when(execution.getVariable("quantite")).thenReturn(quantite);
    }

    @Test
    void produitAvecStockSuffisantEstDisponible() throws Exception {
        demande(2, 1);
        when(client.get("/produits/2")).thenReturn(new HttpResult(200,
                "{\"id\":2,\"nom\":\"Souris sans fil\",\"prix\":49.90,\"stock\":40}"));
        delegate().execute(execution);
        verify(execution).setVariable("produitDisponible", true);
        verify(execution).setVariable("stockDisponible", 40);
        verify(execution).setVariable("produitNom", "Souris sans fil");
    }

    @Test
    void stockInsuffisantRendLeProduitIndisponible() throws Exception {
        demande(1, 999);
        when(client.get("/produits/1")).thenReturn(new HttpResult(200,
                "{\"id\":1,\"nom\":\"Ordinateur portable\",\"prix\":1899.00,\"stock\":11}"));
        delegate().execute(execution);
        verify(execution).setVariable("produitDisponible", false);
        verify(execution).setVariable("messageErreur", "Stock insuffisant : 11 disponible(s), 999 demande(s).");
    }

    @Test
    void produitInexistantRenvoie404() throws Exception {
        demande(999, 1);
        when(client.get("/produits/999")).thenReturn(new HttpResult(404,
                "{\"status\":404,\"erreur\":\"Produit 999 introuvable.\"}"));
        delegate().execute(execution);
        verify(execution).setVariable("produitHttpStatus", 404);
        verify(execution).setVariable("produitDisponible", false);
        verify(execution).setVariable("messageErreur", "Produit 999 introuvable.");
    }

    @Test
    void unishopInjoignableEstTraiteCommeIndisponible() throws Exception {
        demande(2, 1);
        when(client.get(anyString())).thenThrow(new IOException("Connection refused"));
        delegate().execute(execution);
        verify(execution).setVariable("produitHttpStatus", 0);
        verify(execution).setVariable("produitDisponible", false);
        verify(execution).setVariable("messageErreur", "UniShop injoignable : Connection refused");
    }
}
