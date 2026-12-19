@echo off
call "%~dp0config.cmd"
echo === Deploiement du BPMN dans Camunda 7 (%CAMUNDA%)
curl -s -X POST %CAMUNDA%/deployment/create -F "deployment-name=UniShop-Commande" -F "deploy-changed-only=true" -F "unishop-commande-camunda7.bpmn=@%~dp0..\bpmn\unishop-commande-camunda7.bpmn"
echo.
echo === Definitions de processus deployees
curl -s "%CAMUNDA%/process-definition?key=%PROCESS_KEY%&latestVersion=true"
echo.
