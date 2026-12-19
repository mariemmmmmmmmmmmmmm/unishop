package tn.unishop.orchestrateur.delegate;

import org.camunda.bpm.engine.delegate.DelegateExecution;
import org.camunda.bpm.engine.delegate.ExecutionListener;
import org.springframework.stereotype.Component;

/** Memorise dans la variable « resultat » l'evenement de fin atteint par l'instance. */
@Component("resultatListener")
public class ResultatListener implements ExecutionListener {
    @Override
    public void notify(DelegateExecution execution) {
        String fin = execution.getCurrentActivityId();
        String resultat;
        if ("Fin_Confirmee".equals(fin)) {
            resultat = "COMMANDE_CONFIRMEE";
        } else if ("Fin_Indisponible".equals(fin)) {
            resultat = "PRODUIT_INDISPONIBLE";
        } else {
            resultat = "COMMANDE_NON_CONFIRMEE";
        }
        execution.setVariable("resultat", resultat);
    }
}
