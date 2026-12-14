$ErrorActionPreference = 'Stop'
$raiz = $PSScriptRoot
$api = Join-Path $raiz 'api'
$frontend = Join-Path $raiz 'frontend'
$probe = Join-Path $raiz 'tools/comprobar-arranque.cjs'
$backendCA = Join-Path $api 'local/https.crt'

function Esperar-Servicio($proceso, [string]$modo, [int]$segundos) {
    $limite = (Get-Date).AddSeconds($segundos)
    while ((Get-Date) -lt $limite) {
        $proceso.Refresh()
        if ($proceso.HasExited) { throw "El proceso $modo se detuvo. Revisa su ventana." }
        & node --use-system-ca $probe $modo $backendCA
        if ($LASTEXITCODE -eq 0) { return }
        Start-Sleep -Seconds 2
    }
    throw "No se pudo verificar $modo mediante HTTPS. Revisa su ventana y los certificados. No se deshabilito TLS."
}

try {
    foreach ($archivo in @('api/local/VERIFICADO.txt','api/local/https.crt','api/target/gestion-evaluaciones-0.0.1-SNAPSHOT.jar','frontend/node_modules/next/package.json')) {
        if (!(Test-Path -LiteralPath (Join-Path $raiz $archivo))) {
            throw "Falta $archivo. Completa la instalacion indicada en README.md."
        }
    }
    if (!(Get-Command node.exe -ErrorAction SilentlyContinue)) { throw 'Instala Node.js 24 y npm.' }
    if (!(Get-Command npm.cmd -ErrorAction SilentlyContinue)) { throw 'No se encontro npm.' }
    & node -e 'process.exit(parseInt(process.versions.node, 10) >= 24 ? 0 : 1)'
    if ($LASTEXITCODE -ne 0) { throw 'Se requiere Node.js 24 o posterior compatible.' }
    $ocupados = @(Get-NetTCPConnection -State Listen -LocalPort 3000,8443 -ErrorAction SilentlyContinue)
    if ($ocupados.Count -gt 0) { throw '3000 o 8443 ya esta en uso. Deten los servidores anteriores con Ctrl+C; deja Docker abierto. No se cerrara ningun proceso automaticamente.' }
    $env:G27_INICIO_UNIFICADO = '1'
    Write-Host 'Iniciando Spring Boot y servicios Docker...'
    $backend = Start-Process -FilePath $env:ComSpec -ArgumentList '/d','/c','INICIAR.cmd' -WorkingDirectory $api -PassThru
    Esperar-Servicio $backend 'backend' 600
    Write-Host 'Backend verificado. Iniciando Next.js...'
    $web = Start-Process -FilePath $env:ComSpec -ArgumentList '/d','/c','INICIAR_FRONTEND.cmd' -WorkingDirectory $frontend -PassThru
    Esperar-Servicio $web 'frontend' 300
    Write-Host 'Sistema listo: https://localhost:3000' -ForegroundColor Green
    Write-Host 'Credenciales locales: api/local/ACCESO_CONSULTOR.txt (no compartir).'
    Write-Host 'Para detener, usa Ctrl+C en las dos ventanas de servidores. Conserva Docker y sus volumenes.'
    try { Start-Process 'https://localhost:3000' } catch { Write-Host 'Abre https://localhost:3000 manualmente.' }
    exit 0
} catch {
    Write-Host "ERROR: $($_.Exception.Message)" -ForegroundColor Red
    Write-Host 'Si se abrieron ventanas de servidores, revisalas y detenlas con Ctrl+C antes de reintentar.'
    exit 1
}
