# Évaluation 4 - UniShop en microservices

| Service | Rôle | Base | Port |
|---|---|---|---|
| catalogue-service | produits, recherche, stock | unishop_catalogue (MySQL 3307) | 9001 |
| commande-service | clients, commandes | unishop_commandes (MySQL 3308) | 9002 |
| api-gateway | point d'entrée unique | aucune | 9000 |

## Étape 2 - bases de données
```
docker compose up -d
docker compose ps
```
