# =====================================================================
#  generar_carga.ps1 - Genera carga HTTP contra el Minimarket El Sol
#  para observar CPU, memoria y clases en Java VisualVM.
#
#  Uso:
#    powershell -ExecutionPolicy Bypass -File generar_carga.ps1
#    powershell -ExecutionPolicy Bypass -File generar_carga.ps1 -Segundos 120
#
#  No crea ventas: solo consulta paginas y descarga PDFs, para que la
#  base de datos del Bloque 4 quede intacta.
# =====================================================================
param(
    [int]$Segundos = 60
)

$base = "http://localhost:8080/PROYECTO_EL_SOL_WEB"
$sesion = New-Object Microsoft.PowerShell.Commands.WebRequestSession

Write-Host "Login como admin..."
$login = Invoke-WebRequest -Uri "$base/login" -Method Post `
    -Body @{ usuario = 'admin'; clave = 'Admin#2026' } `
    -ContentType 'application/x-www-form-urlencoded' `
    -WebSession $sesion -UseBasicParsing -MaximumRedirection 5
Write-Host "Login: $($login.StatusCode)"

$rutas = @(
    '/menu',
    '/reportes',
    '/cierre',
    '/productos',
    '/categorias',
    '/reportes/pdf?bloque=ventas',
    '/reportes/pdf?bloque=indicadores',
    '/reportes/pdf?bloque=maxminpromedio',
    '/comprobante?id=1'
)

$fin = (Get-Date).AddSeconds($Segundos)
$peticiones = 0
$errores = 0

Write-Host "Generando carga durante $Segundos segundos..."
while ((Get-Date) -lt $fin) {
    foreach ($ruta in $rutas) {
        if ((Get-Date) -ge $fin) { break }
        try {
            Invoke-WebRequest -Uri "$base$ruta" -WebSession $sesion `
                -UseBasicParsing -TimeoutSec 15 | Out-Null
            $peticiones++
        } catch {
            $errores++
        }
    }
    Start-Sleep -Milliseconds 80
}

Write-Host ""
Write-Host "Listo. Peticiones OK: $peticiones | errores: $errores"
Write-Host "Captura VisualVM ahora o mientras corre este script."
