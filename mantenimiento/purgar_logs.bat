@echo off
REM ============================================================================
REM  purgar_logs.bat - Purga de archivos de registro antiguos
REM  Elimina logs de Tomcat y de la aplicacion con mas de RETENCION_DIAS dias.
REM ============================================================================
setlocal enabledelayedexpansion

REM Tomcat se puede indicar con la variable de entorno TOMCAT_HOME.
if not defined TOMCAT_HOME set "TOMCAT_HOME=%USERPROFILE%\tomcat10"
set "APP_LOG=%TOMCAT_HOME%\bin\logs"
set "RETENCION_DIAS=30"
set "LOG=%~dp0backup.log"

set "BORRADOS=0"

echo [INFO] Purgando logs con mas de %RETENCION_DIAS% dias...

if exist "%TOMCAT_HOME%\logs" (
    forfiles /p "%TOMCAT_HOME%\logs" /m *.log /d -%RETENCION_DIAS% /c "cmd /c del @path" >nul 2>&1
    forfiles /p "%TOMCAT_HOME%\logs" /m *.txt /d -%RETENCION_DIAS% /c "cmd /c del @path" >nul 2>&1
    echo [OK] Logs de Tomcat procesados.
)

if exist "%APP_LOG%" (
    forfiles /p "%APP_LOG%" /m *.log /d -%RETENCION_DIAS% /c "cmd /c del @path" >nul 2>&1
    echo [OK] Logs de la aplicacion procesados.
)

>>"%LOG%" echo %DATE% %TIME% OK purga de logs (retencion %RETENCION_DIAS% dias)
echo [OK] Purga completada.
endlocal
