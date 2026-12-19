package tn.unishop.orchestrateur.web;

import org.camunda.bpm.engine.HistoryService;
import org.camunda.bpm.engine.RuntimeService;
import org.camunda.bpm.engine.history.HistoricVariableInstance;
import org.camunda.bpm.engine.runtime.ProcessInstance;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Point d'entree du client : demarre une instance du processus « Passer une commande »
 * et renvoie le resultat. Les Service Tasks etant synchrones, l'instance est terminee au retour.
 */
@RestController
@RequestMapping("/orchestrateur")
public class CommandeProcessController {
    private static final String PROCESS_KEY = "passer-commande";
    private static final Set<String> VARIABLES_RENVOYEES = Set.of(
            "resultat", "commandeId", "montantTotal", "produitNom", "stockDisponible",
            "produitHttpStatus", "commandeHttpStatus", "messageErreur", "statutIncertain");

    private final RuntimeService runtimeService;
    private final HistoryService historyService;

    public CommandeProcessController(RuntimeService runtimeService, HistoryService historyService) {
        this.runtimeService = runtimeService;
        this.historyService = historyService;
    }

    @PostMapping("/commandes")
    public Map<String, Object> passerCommande(@RequestBody DemandeCommande demande) {
        Map<String, Object> variables = new HashMap<>();
        variables.put("nom", demande.nom());
        variables.put("email", demande.email());
        variables.put("produitId", demande.produitId());
        variables.put("quantite", demande.quantite());

        ProcessInstance instance = runtimeService.startProcessInstanceByKey(PROCESS_KEY, variables);

        Map<String, Object> reponse = new LinkedHashMap<>();
        reponse.put("processInstanceId", instance.getId());
        List<HistoricVariableInstance> historique = historyService
                .createHistoricVariableInstanceQuery().processInstanceId(instance.getId()).list();
        for (HistoricVariableInstance v : historique) {
            if (VARIABLES_RENVOYEES.contains(v.getName())) {
                reponse.put(v.getName(), v.getValue());
            }
        }
        return reponse;
    }
}
