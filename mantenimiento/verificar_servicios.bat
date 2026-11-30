@echo off
REM ============================================================================
REM  verificar_servicios.bat - Chequeo de salud del sistema
REM  Verifica: servicio MySQL, Tomcat escuchando en 8080 y respuesta HTTP de la app.
REM  Salida: mantenimiento\salud.log
REM ============================================================================
setlocal enabledelayedexpansion

set "LOG=%~dp0salud.log"
set "URL=http://localhost:8080/PROYECTO_EL_SOL_WEB/login"
set "ESTADO=OK"

>>"%LOG%" echo ============================================================
>>"%LOG%" echo Verificacion: %DATE% %TIME%

REM --- 1) Servicio MySQL ---
sc query MySQL80 | find "RUNNING" >nul
if errorlevel 1 (
    set "ESTADO=FALLA"
    echo [FALLA] El servicio MySQL80 no esta en ejecucion.
    >>"%LOG%" echo [FALLA] MySQL80 no esta RUNNING
) else (
    echo [OK] Servicio MySQL80 en ejecucion.
    >>"%LOG%" echo [OK] MySQL80 RUNNING
)

REM --- 2) Puerto 8080 (Tomcat) ---
netstat -ano | find ":8080" | find "LISTENING" >nul
if errorlevel 1 (
    set "ESTADO=FALLA"
    echo [FALLA] Tomcat no escucha en el puerto 8080.
    >>"%LOG%" echo [FALLA] puerto 8080 no escucha
) else (
    echo [OK] Tomcat escuchando en el puerto 8080.
    >>"%LOG%" echo [OK] puerto 8080 LISTENING
)

REM --- 3) Respuesta HTTP de la aplicacion ---
powershell -NoProfile -Command "try { $r = Invoke-WebRequest -Uri '%URL%' -UseBasicParsing -TimeoutSec 10; exit 0 } catch { exit 1 }"
if errorlevel 1 (
    set "ESTADO=FALLA"
    echo [FALLA] La aplicacion no responde en %URL%
    >>"%LOG%" echo [FALLA] HTTP sin respuesta en %URL%
) else (
    echo [OK] La aplicacion responde en %URL%
    >>"%LOG%" echo [OK] HTTP 200 en %URL%
)

>>"%LOG%" echo RESULTADO GLOBAL: !ESTADO!
echo.
echo Resultado global: !ESTADO!
if "!ESTADO!"=="FALLA" exit /b 1
endlocal
