@echo off
REM Tests du catalogue-service (port 9001). Une capture par appel.
set B=http://localhost:9001/api/produits

echo === 1. Liste des produits (200)
curl -i %B%
echo === 2. Recherche "souris" (200)
curl -i "%B%?q=souris"
echo === 3. Detail produit 2 (200)
curl -i %B%/2
echo === 4. Produit inexistant (404)
curl -i %B%/999
echo === 5. Identifiant invalide (400)
curl -i %B%/abc
echo === 6. Reservation de 1 unite du produit 2 (200, stockRestant 39)
curl -i -X POST %B%/2/reservations -H "Content-Type: application/json" -d "{\"quantite\":1}"
echo === 7. Stock insuffisant (409)
curl -i -X POST %B%/2/reservations -H "Content-Type: application/json" -d "{\"quantite\":9999}"
echo === 8. Quantite invalide (400)
curl -i -X POST %B%/2/reservations -H "Content-Type: application/json" -d "{\"quantite\":0}"
echo === 9. Liberation de 1 unite (200, remet le stock a 40)
curl -i -X POST %B%/2/liberations -H "Content-Type: application/json" -d "{\"quantite\":1}"
echo === 10. Verification du stock (40)
curl -i %B%/2
