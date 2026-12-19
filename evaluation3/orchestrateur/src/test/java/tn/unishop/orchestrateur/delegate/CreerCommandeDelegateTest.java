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
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CreerCommandeDelegateTest {
    @Mock UniShopClient client;
    @Mock DelegateExecution execution;

    private void demande(String email) {
        when(execution.getVariable("nom")).thenReturn("Ali Ben Salah");
        when(execution.getVariable("email")).thenReturn(email);
        when(execution.getVariable("produitId")).thenReturn(2);
        when(execution.getVariable("quantite")).thenReturn(1);
    }

    @Test
    void reponse201ConfirmeLaCommande() throws Exception {
        demande("ali@mail.com");
        when(client.post(eq("/commandes"), anyString())).thenReturn(new HttpResult(201,
                "{\"id\":3,\"montantTotal\":49.90}"));
        new CreerCommandeDelegate(client).execute(execution);
        verify(execution).setVariable("commandeCreee", true);
        verify(execution).setVariable("commandeId", 3);
        verify(execution).setVariable("commandeHttpStatus", 201);
    }

    @Test
    void reponse400NeConfirmePasLaCommande() throws Exception {
        demande("pas-un-email");
        when(client.post(eq("/commandes"), anyString())).thenReturn(new HttpResult(400,
                "{\"status\":400,\"erreur\":\"Veuillez saisir une adresse e-mail valide.\"}"));
        new CreerCommandeDelegate(client).execute(execution);
        verify(execution).setVariable("commandeCreee", false);
        verify(execution).setVariable("messageErreur", "Veuillez saisir une adresse e-mail valide.");
    }

    @Test
    void reponseInconnueNeDeclenchePasDeNouvelEssai() throws Exception {
        demande("ali@mail.com");
        when(client.post(eq("/commandes"), anyString())).thenThrow(new IOException("timeout"));
        new CreerCommandeDelegate(client).execute(execution);
        verify(execution).setVariable("commandeCreee", false);
        verify(execution).setVariable("statutIncertain", true);
    }
}
