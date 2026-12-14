$ErrorActionPreference = 'Stop'
. "$PSScriptRoot\tools\comun.ps1"
$proceso = $null
try {
    if (!(Test-Path -LiteralPath 'local/VERIFICADO.txt')) { throw 'Primero completa INSTALAR.cmd.' }
    if (!(Test-Path -LiteralPath $script:Jar)) { throw 'Falta el JAR compilado. Ejecuta INSTALAR.cmd para compilarlo.' }
    Cargar-Entorno
    if (!(Buscar-Jdk)) { throw 'No se encontro JDK 21. Ejecuta INSTALAR.cmd.' }
    $script:Docker = Docker-Local
    if (!$script:Docker) { throw 'Ejecuta INSTALAR.cmd primero.' }
    Esperar-Docker $script:Docker
    Verificar-PuertoWeb
    Liberar-Instalaciones-Anteriores
    Compose @('up','-d','--wait','--wait-timeout','300')
    $proceso = Arrancar-App
    Esperar-App $proceso
    Mostrar-Acceso
    Write-Host 'Aplicacion lista. Si Chrome advierte sobre el certificado local, revisa que la URL sea https://localhost:8443.' -ForegroundColor Green
    Write-Host 'Mantene esta ventana abierta. Ctrl+C para detener la aplicacion.'
    if ($env:G27_INICIO_UNIFICADO -eq '1') {
        Write-Host 'El lanzador unificado abrira Next.js cuando este listo.'
    } else {
        try { Start-Process 'https://localhost:8443' } catch { Write-Host 'Abre https://localhost:8443 en el navegador.' }
    }
    while (!$proceso.HasExited) { Start-Sleep -Seconds 2; $proceso.Refresh() }
    throw "Spring Boot se detuvo (codigo $($proceso.ExitCode)). Revisa local/app-out.log."
} catch { Write-Host "ERROR: $($_.Exception.Message)" -ForegroundColor Red; exit 1 }
finally { Detener-App $proceso }
