# Évaluation 3 – UniShop SOA : BPMN + Camunda 7 + Worker Java

Architecture : `Client -> Camunda 7 Run (8082) -> Worker Java -> API REST UniShop (Tomcat 11, 8081) -> MySQL`

## Contenu
- `bpmn/unishop-commande-camunda7.bpmn` : processus exécutable (Camunda Platform 7, External Tasks)
- `worker/` : projet Maven du Worker (`mvn compile exec:java`)
- `scripts/` : déploiement, tests T1 à T5, vérification MySQL (Windows, `curl` inclus dans Windows 11)
- `documentation/` : schémas

## Ordre d'exécution
1. MySQL (XAMPP) + Tomcat 11 démarrés, UniShop déployé -> `scripts\tests-api-unishop.cmd` doit afficher HTTP 200.
2. Camunda 7 Run : mettre `server.port: 8082` dans `configuration/default.yml`, puis `start.bat`.
3. `scripts\1-deployer-bpmn.cmd`
4. Dans un 2e terminal : `cd worker` puis `mvn compile exec:java` (laisser tourner).
5. `scripts\2-tester.cmd t1-commande-valide.json` (idem t2, t3, t4).
6. `scripts\3-verifier-mysql.cmd`
7. T5 : arrêter Tomcat, `2-tester.cmd t5-api-indisponible.json`, attendre ~25 s, `4-incidents.cmd` + Cockpit.
