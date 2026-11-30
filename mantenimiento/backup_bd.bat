@echo off
REM ============================================================================
REM  backup_bd.bat - Respaldo automatico de la base de datos elsol_db
REM  Proyecto: Minimarket El Sol - Curso Integrador I
REM  Genera:    mantenimiento\..\backups\elsol_db_AAAAMMDD_HHMMSS.sql
REM  Retencion: 30 dias (configurable en RETENCION_DIAS)
REM ============================================================================
setlocal enabledelayedexpansion

if not defined MYSQL_BIN set "MYSQL_BIN=C:\Program Files\MySQL\MySQL Server 8.0\bin"
set "DB=elsol_db"
set "USUARIO=elsol"
set "CLAVE=elsol123"
set "RETENCION_DIAS=30"
set "DESTINO=%~dp0..\backups"
set "LOG=%~dp0backup.log"

if not exist "%DESTINO%" mkdir "%DESTINO%"

for /f "delims=" %%I in ('powershell -NoProfile -Command "Get-Date -Format yyyyMMdd_HHmmss"') do set "STAMP=%%I"
set "ARCHIVO=%DESTINO%\elsol_db_!STAMP!.sql"

"%MYSQL_BIN%\mysqldump.exe" --user=%USUARIO% --password=%CLAVE% --databases %DB% --routines --triggers --single-transaction --no-tablespaces --result-file="!ARCHIVO!" 2>>"%LOG%"
if errorlevel 1 (
    echo [ERROR] El backup fallo. Revise "%LOG%"
    >>"%LOG%" echo %DATE% %TIME% ERROR backup de %DB%
    exit /b 1
)

echo [OK] Backup generado: !ARCHIVO!
>>"%LOG%" echo %DATE% %TIME% OK !ARCHIVO!

REM --- Politica de retencion: elimina respaldos mas antiguos que RETENCION_DIAS ---
forfiles /p "%DESTINO%" /m *.sql /d -%RETENCION_DIAS% /c "cmd /c del @path" >nul 2>&1
if not errorlevel 1 (
    >>"%LOG%" echo %DATE% %TIME% Retencion aplicada: eliminados respaldos de mas de %RETENCION_DIAS% dias
)

endlocal
