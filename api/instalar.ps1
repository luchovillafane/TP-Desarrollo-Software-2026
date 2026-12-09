$ErrorActionPreference = 'Stop'
. "$PSScriptRoot\tools\comun.ps1"
$proceso = $null
$exito = $false
$log = Join-Path $Root 'instalacion.log'
Start-Transcript -Path $log -Append | Out-Null
try {
    Write-Host 'Grupo 27 - Instalacion final Etapa 8' -ForegroundColor Cyan
    if ([Environment]::OSVersion.Platform -ne 'Win32NT' -or ![Environment]::Is64BitOperatingSystem -or $env:PROCESSOR_ARCHITECTURE -ne 'AMD64') { throw 'Se requiere Windows x64 (Intel/AMD).' }
    if (!(Test-Path -LiteralPath (Join-Path $Root 'pom.xml'))) { throw 'Falta pom.xml. Extrae todo el ZIP antes de ejecutar INSTALAR.cmd.' }
    if (!(Test-Path -LiteralPath 'local')) { New-Item -ItemType Directory -Path 'local' | Out-Null }
    if (Test-Path 'local/VERIFICADO.txt') { Remove-Item -LiteralPath 'local/VERIFICADO.txt' }
    Write-Host '[1/8] Java 21' -ForegroundColor Cyan
    Preparar-Jdk
    Ejecutar $script:Java @('-version')
    Write-Host '[2/8] Docker Desktop / WSL 2' -ForegroundColor Cyan
    $script:Docker = Docker-Local
    if (!$script:Docker -or !(Probar $script:Docker @('--context','desktop-linux','info'))) {
        if (!(Get-Command wsl.exe -ErrorAction SilentlyContinue)) { throw 'Windows no encuentra WSL. Actualiza Windows y vuelve a ejecutar.' }
        if (!(Probar 'wsl.exe' @('--version'))) {
            Write-Host 'Windows solicitara permiso para instalar WSL 2.'
            $p = Start-Process -FilePath "$env:windir\System32\wsl.exe" -ArgumentList '--install','--no-distribution' -Verb RunAs -Wait -PassThru
            if ($p.ExitCode -ne 0 -and $p.ExitCode -ne 3010) { throw "Instalacion WSL: codigo $($p.ExitCode)." }
            Write-Host 'Reinicia Windows y vuelve a abrir INSTALAR.cmd.' -ForegroundColor Yellow
            exit 2
        }
        $vmp = Get-CimInstance Win32_OptionalFeature -Filter "Name='VirtualMachinePlatform'" -ErrorAction SilentlyContinue
        if ($vmp -and $vmp.InstallState -ne 1) {
            $p = Start-Process -FilePath "$env:windir\System32\dism.exe" -ArgumentList '/Online','/Enable-Feature','/FeatureName:VirtualMachinePlatform','/All','/NoRestart' -Verb RunAs -Wait -PassThru
            if ($p.ExitCode -ne 0 -and $p.ExitCode -ne 3010) { throw "VirtualMachinePlatform: codigo $($p.ExitCode)." }
            Write-Host 'Reinicia Windows y vuelve a abrir INSTALAR.cmd.' -ForegroundColor Yellow
            exit 2
        }
        if (!(Docker-App) -and !$script:Docker) {
            if (!(Probar 'wsl.exe' @('--update'))) {
                Write-Host 'Windows solicitara permiso para actualizar WSL.'
                $p = Start-Process -FilePath "$env:windir\System32\wsl.exe" -ArgumentList '--update' -Verb RunAs -Wait -PassThru
                if ($p.ExitCode -eq 3010) { Write-Host 'Reinicia Windows y vuelve a abrir INSTALAR.cmd.'; exit 2 }
                if ($p.ExitCode -ne 0) { throw 'No se pudo actualizar WSL. Revisa Windows Update.' }
            }
            Ejecutar 'wsl.exe' @('--set-default-version','2')
            if ((Read-Host 'Docker Desktop no esta instalado. Autorizar descarga e instalacion oficial? [S/N]') -notmatch '^[sS]$') { throw 'Instalacion Docker cancelada.' }
            $inst = Join-Path $env:TEMP 'Grupo27-Docker-Desktop-Installer.exe'
            [Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12
            Write-Host 'Descargando Docker Desktop oficial...'
            $old = $ProgressPreference
            try { $ProgressPreference = 'SilentlyContinue'; Invoke-WebRequest -UseBasicParsing -Uri 'https://desktop.docker.com/win/main/amd64/Docker%20Desktop%20Installer.exe' -OutFile $inst } finally { $ProgressPreference = $old }
            $firma = Get-AuthenticodeSignature -FilePath $inst
            if ($firma.Status -ne 'Valid' -or $firma.SignerCertificate.Subject -notmatch 'Docker') { throw 'Firma digital de Docker no valida.' }
            $p = Start-Process -FilePath $inst -ArgumentList 'install','--backend=wsl-2' -Verb RunAs -Wait -PassThru
            if ($p.ExitCode -eq 3010) { Write-Host 'Reinicia Windows y vuelve a abrir INSTALAR.cmd.'; exit 2 }
            if ($p.ExitCode -ne 0) { throw "Instalador Docker: codigo $($p.ExitCode)." }
            Remove-Item -LiteralPath $inst
        }
        $script:Docker = Docker-Local
        if (!$script:Docker) { throw 'Docker CLI no encontrado. Cierra la ventana y vuelve a abrir INSTALAR.cmd tras instalar Docker.' }
    }
    Esperar-Docker $script:Docker
    Ejecutar $script:Docker @('--context','desktop-linux','compose','version')
    Write-Host '[3/8] Compilacion del ejecutable (JAR)' -ForegroundColor Cyan
    Preparar-Jar
    Write-Host '[4/8] Configuracion local y contenedores' -ForegroundColor Cyan
    Crear-Entorno
    Verificar-PuertoWeb
    Liberar-Instalaciones-Anteriores
    Compose @('up','-d','--build','--wait','--wait-timeout','300')
    Compose @('ps')
    Write-Host '[5/8] Certificados HTTPS y LDAPS' -ForegroundColor Cyan
    Preparar-Certificados
    Write-Host '[6/8] Arranque y migraciones V1-V5' -ForegroundColor Cyan
    $proceso = Arrancar-App
    Esperar-App $proceso
    Write-Host '[7/8] Datos iniciales' -ForegroundColor Cyan
    Cargar-Demo
    Write-Host '[8/8] Prueba real del inicio y cierre de sesion del consultor' -ForegroundColor Cyan
    Ejecutar $script:Java ((Java-Argumentos) + @('-cp',(Join-Path $Root 'local'),'VerificarHttps','--login'))
    Guardar-Acceso
    [IO.File]::WriteAllText((Join-Path $Root 'local/VERIFICADO.txt'), "HTTPS, LDAP, V1-V5, catalogo y login verificados: $(Get-Date -Format o)")
    $exito = $true
    Write-Host 'INSTALACION COMPLETA Y LOGIN VERIFICADO.' -ForegroundColor Green
} catch {
    Write-Host "ERROR: $($_.Exception.Message)" -ForegroundColor Red
    Write-Host 'Revisa instalacion.log y Proyecto/local/app-out.log. No borres .env ni los volumenes.'
    exit 1
} finally {
    Detener-App $proceso
    Stop-Transcript | Out-Null
}
if ($exito) {
    Mostrar-Acceso
    Write-Host 'Ahora abre INICIAR.cmd para usar el sistema.' -ForegroundColor Green
}
