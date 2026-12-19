# UniShop – Orchestrateur BPMN (Évaluation 3)

Processus BPMN 2.0 exécutable « Passer une commande » qui orchestre les services REST d'UniShop
(`GET /api/produits/{id}` puis `POST /api/commandes`). Moteur : Camunda 7.24.0 (Spring Boot 3.5.7).

| Élément | Valeur |
|---|---|
| UniShop (services REST) | `http://localhost:8081/UniShop/api` (Tomcat 11) |
| Orchestrateur | `http://localhost:8082` |
| Processus | `src/main/resources/passer-commande.bpmn` |
| Cockpit (historique) | `http://localhost:8082/camunda/app/cockpit/` (admin / admin) |

## Prérequis
JDK 17+, Maven, MySQL (XAMPP) démarré, UniShop déployé dans Tomcat (port 8081).

## Lancer
```bat
cd orchestrateur
mvn clean package
mvn spring-boot:run
```

## Démarrer le processus
```bat
curl -i -X POST http://localhost:8082/orchestrateur/commandes -H "Content-Type: application/json" ^
  -d "{\"nom\":\"Ali Ben Salah\",\"email\":\"ali@mail.com\",\"produitId\":2,\"quantite\":1}"
```
Réponse : `resultat` vaut `COMMANDE_CONFIRMEE`, `PRODUIT_INDISPONIBLE` ou `COMMANDE_NON_CONFIRMEE`.

## Scénarios
| N° | Entrées | Résultat |
|---|---|---|
| S1 | produitId 2, quantité 1 | COMMANDE_CONFIRMEE |
| S2 | produitId 999 | PRODUIT_INDISPONIBLE (404) |
| S3 | produitId 1, quantité 999 | PRODUIT_INDISPONIBLE (stock) |
| S4 | UniShop arrêté | PRODUIT_INDISPONIBLE (injoignable) |
| S5 | e-mail invalide | COMMANDE_NON_CONFIRMEE (400) |
