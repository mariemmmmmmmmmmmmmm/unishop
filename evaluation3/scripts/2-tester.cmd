@echo off
REM Usage : 2-tester.cmd t1-commande-valide.json
call "%~dp0config.cmd"
if "%~1"=="" (echo Usage : 2-tester.cmd ^<fichier.json^> & exit /b 1)
echo === Demarrage d'une instance avec %~1
curl -s -X POST -H "Content-Type: application/json" -d @"%~dp0%~1" %CAMUNDA%/process-definition/key/%PROCESS_KEY%/start
echo.
echo === Attente du Worker (8 s)...
timeout /t 8 /nobreak >nul
echo === Derniere instance : voir "endActivityId" (= evenement de fin atteint) et "state"
curl -s "%CAMUNDA%/history/process-instance?processDefinitionKey=%PROCESS_KEY%&sortBy=startTime&sortOrder=desc&maxResults=1"
echo.
