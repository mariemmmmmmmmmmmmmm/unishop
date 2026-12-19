@echo off
REM Tests de l'API REST UniShop (Tomcat sur le port 8081). Lancer depuis cmd.exe, une capture par appel.
set B=http://localhost:8081/UniShop/api

echo === 1. Liste des produits (200)
curl -i %B%/produits
echo === 2. Recherche "souris" (200)
curl -i "%B%/produits?q=souris"
echo === 3. Detail produit 1 (200)
curl -i %B%/produits/1
echo === 4. Produit inexistant (404)
curl -i %B%/produits/999
echo === 5. Identifiant invalide (400)
curl -i %B%/produits/abc
echo === 6. Creation de commande (201)
curl -i -X POST %B%/commandes -H "Content-Type: application/json" -d "{\"nom\":\"Ali Ben Salah\",\"email\":\"ali@mail.com\",\"produitId\":2,\"quantite\":1}"
echo === 7. E-mail invalide (400)
curl -i -X POST %B%/commandes -H "Content-Type: application/json" -d "{\"nom\":\"Ali\",\"email\":\"pas-un-email\",\"produitId\":2,\"quantite\":1}"
echo === 8. Stock insuffisant (409)
curl -i -X POST %B%/commandes -H "Content-Type: application/json" -d "{\"nom\":\"Ali\",\"email\":\"ali@mail.com\",\"produitId\":2,\"quantite\":9999}"
echo === 9. Produit inexistant dans une commande (404)
curl -i -X POST %B%/commandes -H "Content-Type: application/json" -d "{\"nom\":\"Ali\",\"email\":\"ali@mail.com\",\"produitId\":999,\"quantite\":1}"
echo === 10. JSON invalide (400)
curl -i -X POST %B%/commandes -H "Content-Type: application/json" -d "{pas du json"
echo === 11. Consultation d'une commande (200) - adapter l'id
curl -i %B%/commandes/3
echo === 12. Commande inexistante (404)
curl -i %B%/commandes/9999
