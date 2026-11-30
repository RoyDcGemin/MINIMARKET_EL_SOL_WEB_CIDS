@echo off
REM ============================================================================
REM  restore_bd.bat - Restauracion de la base de datos elsol_db
REM  Uso: restore_bd.bat "backups\elsol_db_20261130_230000.sql"
REM ============================================================================
setlocal enabledelayedexpansion

set "MYSQL_BIN=C:\Program Files\MySQL\MySQL Server 8.0\bin"
set "USUARIO=elsol"
set "CLAVE=elsol123"

if "%~1"=="" (
    echo Uso: restore_bd.bat ^<archivo.sql^>
    echo Ejemplo: restore_bd.bat "backups\elsol_db_20261130_230000.sql"
    exit /b 1
)

if not exist "%~1" (
    echo [ERROR] No existe el archivo "%~1"
    exit /b 1
)

echo ============================================================
echo  RESTAURACION DE LA BASE DE DATOS elsol_db
echo  Archivo: %~1
echo ============================================================
echo  ADVERTENCIA: se sobrescribiran los datos actuales.
set /p CONFIRMA="Escriba SI para continuar: "
if /i not "%CONFIRMA%"=="SI" (
    echo Operacion cancelada.
    exit /b 1
)

"%MYSQL_BIN%\mysql.exe" --user=%USUARIO% --password=%CLAVE% < "%~1"
if errorlevel 1 (
    echo [ERROR] La restauracion fallo.
    exit /b 1
)

echo [OK] Restauracion completada desde "%~1"
endlocal
