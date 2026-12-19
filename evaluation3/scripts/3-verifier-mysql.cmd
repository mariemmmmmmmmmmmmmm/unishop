@echo off
REM Adapter le chemin de mysql.exe si XAMPP n'est pas dans C:\xampp
echo === Dernieres commandes en base
C:\xampp\mysql\bin\mysql.exe -u root -e "USE unishop_db; SELECT c.id, cl.nom, cl.email, c.statut, c.montant_total, c.date_commande FROM Commande c JOIN Client cl ON cl.id=c.client_id ORDER BY c.id DESC LIMIT 5;"
echo === Lignes de commande et stock
C:\xampp\mysql\bin\mysql.exe -u root -e "USE unishop_db; SELECT * FROM LigneCommande ORDER BY commande_id DESC LIMIT 5; SELECT id, nom, stock FROM Produit;"
