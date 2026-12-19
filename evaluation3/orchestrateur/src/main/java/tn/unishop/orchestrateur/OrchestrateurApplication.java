package tn.unishop.orchestrateur;

import org.camunda.bpm.engine.RepositoryService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

/** Demarre le moteur BPMN et deploie explicitement passer-commande.bpmn. */
@SpringBootApplication
public class OrchestrateurApplication {

    public static void main(String[] args) {
        SpringApplication.run(OrchestrateurApplication.class, args);
    }

    /** Deploiement du processus au demarrage (le filtre evite les doublons). */
    @Bean
    CommandLineRunner deployerProcessus(RepositoryService repositoryService) {
        return args -> repositoryService.createDeployment()
                .name("unishop-orchestrateur")
                .addClasspathResource("passer-commande.bpmn")
                .enableDuplicateFiltering(true)
                .deploy();
    }
}