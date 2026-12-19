@echo off
REM Controle rapide que l'API UniShop repond avant de lancer le processus
call "%~dp0config.cmd"
echo === GET /api/produits/2
curl -i %UNISHOP%/produits/2
