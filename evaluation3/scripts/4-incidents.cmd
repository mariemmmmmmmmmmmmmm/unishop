@echo off
call "%~dp0config.cmd"
echo === Incidents ouverts (test T5 : API indisponible)
curl -s "%CAMUNDA%/incident?processDefinitionKeyIn=%PROCESS_KEY%"
echo.
echo === Taches externes en cours (avec retries restants)
curl -s "%CAMUNDA%/external-task?processDefinitionKey=%PROCESS_KEY%"
echo.
