@echo off
REM ============================================================================
REM  programar_tareas.bat - Registra las tareas programadas de mantenimiento
REM  Crea 2 tareas en el Programador de tareas de Windows:
REM     ElSol_Backup_Diario   -> todos los dias a las 23:00
REM     ElSol_Purga_Logs      -> todos los domingos a las 23:30
REM  Ejecutar UNA sola vez. Requiere permisos de administrador.
REM ============================================================================
setlocal

set "BASE=%~dp0"
set "BACKUP=%BASE%backup_bd.bat"
set "PURGA=%BASE%purgar_logs.bat"

echo ============================================================
echo  Registro de tareas programadas - Minimarket El Sol
echo ============================================================
echo.

net session >nul 2>&1
if errorlevel 1 (
    echo [ERROR] Ejecute este script como Administrador.
    echo         Clic derecho ^> "Ejecutar como administrador".
    exit /b 1
)

echo [1/2] Backup diario de la base de datos (23:00)...
schtasks /create /tn "ElSol_Backup_Diario" /tr "\"%BACKUP%\"" /sc daily /st 23:00 /f
if errorlevel 1 (echo [ERROR] No se pudo crear ElSol_Backup_Diario) else (echo [OK] ElSol_Backup_Diario creada)

echo.
echo [2/2] Purga semanal de logs (domingos 23:30)...
schtasks /create /tn "ElSol_Purga_Logs" /tr "\"%PURGA%\"" /sc weekly /d SUN /st 23:30 /f
if errorlevel 1 (echo [ERROR] No se pudo crear ElSol_Purga_Logs) else (echo [OK] ElSol_Purga_Logs creada)

echo.
echo ============================================================
echo  Tareas registradas. Verifique con:
echo      schtasks /query /tn "ElSol_Backup_Diario"
echo      schtasks /query /tn "ElSol_Purga_Logs"
echo ============================================================
endlocal
