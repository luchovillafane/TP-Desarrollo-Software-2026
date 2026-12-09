$ErrorActionPreference = 'Stop'
$Root = Split-Path -Parent $PSScriptRoot
Set-Location -LiteralPath $Root
$script:Java = $null
$script:JdkHome = $null
$script:Keytool = $null
$script:Docker = $null
$script:Jar = Join-Path $Root 'target/gestion-evaluaciones-0.0.1-SNAPSHOT.jar'
$env:JAVA_TOOL_OPTIONS = '-Duser.timezone=UTC'
function Ejecutar([string]$Programa, [string[]]$Argumentos) {
    & $Programa @Argumentos
    if ($LASTEXITCODE -ne 0) { throw "Fallo $Programa (codigo $LASTEXITCODE). Consulta el mensaje anterior." }
}
function Probar([string]$Programa, [string[]]$Argumentos) {
    $old = $ErrorActionPreference
    try {
        $ErrorActionPreference = 'Continue'
        & $Programa @Argumentos 2>$null | Out-Null
        return ($LASTEXITCODE -eq 0)
    } finally { $ErrorActionPreference = $old }
}
function Nueva-Clave([int]$Cantidad = 24) {
    $bytes = New-Object byte[] $Cantidad
    $rng = [Security.Cryptography.RandomNumberGenerator]::Create()
    try { $rng.GetBytes($bytes) } finally { $rng.Dispose() }
    return ([BitConverter]::ToString($bytes)).Replace('-', '').ToLowerInvariant()
}
function Buscar-Jdk {
    $rutas = @()
    if ($env:JAVA_HOME) { $rutas += (Join-Path $env:JAVA_HOME 'bin') }
    $cmd = Get-Command javac.exe -ErrorAction SilentlyContinue
    if ($cmd) { $rutas += (Split-Path -Parent $cmd.Source) }
    foreach ($base in @("$env:ProgramFiles\Eclipse Adoptium", "$env:ProgramFiles\Java", "$env:ProgramFiles\Microsoft", "$env:ProgramFiles\Amazon Corretto", "$env:LOCALAPPDATA\Programs\Eclipse Adoptium")) {
        if (Test-Path -LiteralPath $base) {
            $rutas += @(Get-ChildItem -LiteralPath $base -Directory | ForEach-Object { Join-Path $_.FullName 'bin' })
        }
    }
    foreach ($bin in ($rutas | Select-Object -Unique)) {
        $java = Join-Path $bin 'java.exe'; $javac = Join-Path $bin 'javac.exe'; $kt = Join-Path $bin 'keytool.exe'
        if (!(Test-Path -LiteralPath $java) -or !(Test-Path -LiteralPath $javac) -or !(Test-Path -LiteralPath $kt)) { continue }
        $old = $ErrorActionPreference
        try { $ErrorActionPreference = 'Continue'; $v = (& $javac -version 2>&1 | Out-String) } finally { $ErrorActionPreference = $old }
        if ($LASTEXITCODE -eq 0 -and $v -match 'javac 21(\.|\s|$)') {
            $script:Java = $java; $script:Keytool = $kt; $script:JdkHome = (Split-Path -Parent $bin); return $true
        }
    }
    return $false
}
function Preparar-Jdk {
    if (Buscar-Jdk) { return }
    $winget = Get-Command winget.exe -ErrorAction SilentlyContinue
    if (!$winget) { throw 'Se necesita JDK 21. Instala Eclipse Temurin 21 JDK x64 desde https://adoptium.net/ y vuelve a abrir INSTALAR.cmd (Windows no tiene winget).' }
    Write-Host 'No se encontro JDK 21. Se instalara Eclipse Temurin 21 mediante Windows Package Manager.' -ForegroundColor Yellow
    if ((Read-Host 'Autorizar instalacion de JDK 21? [S/N]') -notmatch '^[sS]$') { throw 'Instalacion de JDK cancelada.' }
    Ejecutar $winget.Source @('install','--id','EclipseAdoptium.Temurin.21.JDK','--exact','--source','winget','--accept-package-agreements','--accept-source-agreements')
    if (!(Buscar-Jdk)) { throw 'JDK instalado, pero aun no se detecta. Cierra esta ventana y vuelve a abrir INSTALAR.cmd.' }
}
function Buscar-Maven {
    foreach ($var in @($env:MAVEN_HOME, $env:M2_HOME)) {
        if ($var) {
            $candidato = Join-Path (Join-Path $var 'bin') 'mvn.cmd'
            if (Test-Path -LiteralPath $candidato) { return $candidato }
        }
    }
    foreach ($nombre in @('mvn.cmd', 'mvn.bat')) {
        $cmd = Get-Command $nombre -ErrorAction SilentlyContinue
        if ($cmd -and $cmd.Source -and (Test-Path -LiteralPath $cmd.Source)) {
            return $cmd.Source
        }
    }
    return $null
}
function Preparar-Jar {
    if (Test-Path -LiteralPath $script:Jar) {
        Write-Host "Ejecutable JAR ya presente: $script:Jar"
        return
    }
    Write-Host 'No se incluye el JAR precompilado (limite de 20 MB del campus). Compilando desde las fuentes...' -ForegroundColor Yellow
    $mvn = Buscar-Maven
    if ($mvn) {
        Write-Host "Compilando con Maven local ($mvn)..."
        $oldJavaHome = $env:JAVA_HOME
        $oldPref = $ErrorActionPreference
        try {
            if ($script:JdkHome) { $env:JAVA_HOME = $script:JdkHome }
            $ErrorActionPreference = 'Continue'
            & $mvn '-B' '-DskipTests' 'clean' 'package'
            $codigo = $LASTEXITCODE
        } finally {
            $ErrorActionPreference = $oldPref
            if ($null -eq $oldJavaHome) { Remove-Item Env:JAVA_HOME -ErrorAction SilentlyContinue } else { $env:JAVA_HOME = $oldJavaHome }
        }
        if ($codigo -eq 0 -and (Test-Path -LiteralPath $script:Jar)) {
            Write-Host 'JAR compilado correctamente con Maven local.' -ForegroundColor Green
            return
        }
        Write-Host "Maven local no pudo compilar (codigo $codigo). Se compilara automaticamente con Docker (maven:3.9-eclipse-temurin-21)..." -ForegroundColor Yellow
    } else {
        Write-Host 'Maven no esta instalado en Windows. Compilando automaticamente con Docker (maven:3.9-eclipse-temurin-21)...' -ForegroundColor Yellow
    }
    Ejecutar $script:Docker @(
        '--context', 'desktop-linux', 'run', '--rm',
        '-v', "${Root}:/workspace",
        '-v', 'grupo27-m2-cache:/root/.m2',
        '-w', '/workspace',
        'maven:3.9-eclipse-temurin-21',
        'mvn', '-B', '-DskipTests', 'clean', 'package'
    )
    if (!(Test-Path -LiteralPath $script:Jar)) {
        throw 'La compilacion termino pero no se genero Proyecto/target/gestion-evaluaciones-0.0.1-SNAPSHOT.jar.'
    }
    Write-Host 'JAR compilado correctamente mediante Docker.' -ForegroundColor Green
}
function Cargar-Entorno {
    if (!(Test-Path -LiteralPath '.env')) { throw 'Primero ejecuta INSTALAR.cmd.' }
    $valores = @{}
    foreach ($linea in Get-Content -LiteralPath '.env') {
        if ($linea -match '^([A-Z_]+)=([a-z0-9-]+)$') { $valores[$Matches[1]] = $Matches[2] }
    }
    foreach ($nombre in @('DB_PASSWORD','PGADMIN_PASSWORD','LDAP_ADMIN_PASSWORD','LDAP_TEST_PASSWORD','TLS_PASSWORD','COMPOSE_PROJECT_NAME')) {
        if (!$valores.ContainsKey($nombre)) { throw "Falta $nombre en .env. No borres el archivo; usa la carpeta original o extrae el ZIP en una carpeta nueva." }
        [Environment]::SetEnvironmentVariable($nombre, $valores[$nombre], 'Process')
    }
    if ($env:LDAP_TEST_PASSWORD -notmatch '^[a-f0-9]{1,20}$') { throw 'La clave local del consultor no cumple el limite de 20 caracteres. Usa una extraccion limpia del ZIP corregido.' }
    if ($env:COMPOSE_PROJECT_NAME -notmatch '^grupo27-entrega-[a-f0-9]{12}$') { throw 'Nombre de instalacion local no valido.' }
    $env:G27_IA_MODO = 'SIMULADA'
    $env:SERVER_SSL_KEY_STORE = ([Uri]::new((Join-Path $Root 'local/https.p12'))).AbsoluteUri
    Remove-Item Env:SERVER_SSL_TRUST_STORE -ErrorAction SilentlyContinue
}
function Crear-Entorno {
    if (!(Test-Path -LiteralPath '.env')) {
        $lineas = @(foreach ($nombre in @('DB_PASSWORD','PGADMIN_PASSWORD','LDAP_ADMIN_PASSWORD','TLS_PASSWORD')) { "$nombre=$(Nueva-Clave)" })
        $lineas += "LDAP_TEST_PASSWORD=$(Nueva-Clave 10)"
        $lineas += "COMPOSE_PROJECT_NAME=grupo27-entrega-$(Nueva-Clave 6)"
        [IO.File]::WriteAllLines((Join-Path $Root '.env'), [string[]]$lineas, (New-Object Text.UTF8Encoding($false)))
    }
    Cargar-Entorno
}
function Docker-Local {
    foreach ($ruta in @("$env:LOCALAPPDATA\Programs\DockerDesktop\resources\bin\docker.exe", "$env:ProgramFiles\Docker\Docker\resources\bin\docker.exe")) {
        if (Test-Path -LiteralPath $ruta) { return $ruta }
    }
    $cmd = Get-Command docker.exe -ErrorAction SilentlyContinue
    if ($cmd) { return $cmd.Source }
    return $null
}
function Docker-App {
    foreach ($ruta in @("$env:LOCALAPPDATA\Programs\DockerDesktop\Docker Desktop.exe", "$env:ProgramFiles\Docker\Docker\Docker Desktop.exe")) {
        if (Test-Path -LiteralPath $ruta) { return $ruta }
    }
    return $null
}
function Esperar-Docker([string]$Docker) {
    if (!(Probar $Docker @('--context','desktop-linux','info'))) {
        $app = Docker-App
        if ($app) { Start-Process -FilePath $app }
        Write-Host 'Iniciando Docker Desktop. Acepta sus condiciones en su ventana si estas de acuerdo.' -ForegroundColor Yellow
    }
    for ($i=0; $i -lt 90; $i++) {
        if (Probar $Docker @('--context','desktop-linux','info')) { return }
        Start-Sleep -Seconds 4
    }
    throw 'Docker Desktop no inicio. Revisa su ventana (licencia, virtualizacion o WSL) y vuelve a ejecutar.'
}
function Compose([string[]]$Argumentos) {
    Ejecutar $script:Docker (@('--context','desktop-linux','compose','--project-name',$env:COMPOSE_PROJECT_NAME,'--env-file',(Join-Path $Root '.env'),'-f',(Join-Path $Root 'compose.yaml')) + $Argumentos)
}
function Sql-Escalar([string]$Sql) {
    $r = & $script:Docker --context desktop-linux compose --project-name $env:COMPOSE_PROJECT_NAME --env-file (Join-Path $Root '.env') -f (Join-Path $Root 'compose.yaml') exec -T postgres psql -X -qAt -v ON_ERROR_STOP=1 -U evaluaciones -d evaluaciones -c $Sql
    if ($LASTEXITCODE -ne 0) { throw 'Fallo la consulta de verificacion PostgreSQL.' }
    return (($r | Out-String).Trim())
}
function Liberar-Instalaciones-Anteriores {
    $filas = & $script:Docker --context desktop-linux ps --filter 'label=com.docker.compose.project' --format '{{.ID}} {{.Labels}}'
    if ($LASTEXITCODE -ne 0) { throw 'No se pudieron consultar los contenedores Docker.' }
    $anteriores = @(foreach ($fila in $filas) {
        if ($fila -match '^([a-f0-9]+) (.*)$') {
            $id = $Matches[1]; $labels = $Matches[2]
            if ($labels -match '(?:^|,)com\.docker\.compose\.project=(grupo27-evaluaciones|grupo27-entrega-[a-f0-9]{12})(?:,|$)' -and $Matches[1] -ne $env:COMPOSE_PROJECT_NAME) { $id }
        }
    })
    if ($anteriores.Count -gt 0) {
        Write-Host 'Hay otra instalacion del Grupo 27 usando los mismos puertos. Se pueden detener sus contenedores sin borrar datos.' -ForegroundColor Yellow
        if ((Read-Host 'Detener solamente esos contenedores? [S/N]') -notmatch '^[sS]$') { throw 'Cierra la instalacion anterior antes de continuar.' }
        foreach ($id in $anteriores) { Ejecutar $script:Docker @('--context','desktop-linux','stop',$id) }
    }
}
function Verificar-PuertoWeb {
    $tcp = New-Object Net.Sockets.TcpClient
    try { try { $tcp.Connect('127.0.0.1',8443) } catch { return }; throw 'El puerto 8443 ya esta en uso. Cierra la ventana INICIAR anterior u otra aplicacion que lo use y vuelve a ejecutar.' } finally { $tcp.Dispose() }
}
function Preparar-Certificados {
    Compose @('cp','ldap:/var/lib/ldap-tp/tls/ca.crt','local/ldap-ca.crt')
    if (!(Test-Path -LiteralPath 'local/https.p12')) {
        Ejecutar $script:Keytool @('-genkeypair','-alias','https','-keyalg','RSA','-keysize','2048','-validity','365','-storetype','PKCS12','-keystore','local/https.p12','-storepass:env','TLS_PASSWORD','-dname','CN=localhost','-ext','SAN=dns:localhost,ip:127.0.0.1','-ext','EKU=serverAuth')
    }
    Ejecutar $script:Keytool @('-exportcert','-rfc','-alias','https','-keystore','local/https.p12','-storepass:env','TLS_PASSWORD','-file','local/https.crt')
    $tmpTrust = 'local/trust-nuevo.p12'
    if (Test-Path -LiteralPath $tmpTrust) { Remove-Item -LiteralPath $tmpTrust }
    Ejecutar $script:Keytool @('-importcert','-noprompt','-alias','ldap-ca','-file','local/ldap-ca.crt','-keystore',$tmpTrust,'-storetype','PKCS12','-storepass','changeit')
    Ejecutar $script:Keytool @('-importcert','-noprompt','-alias','https','-file','local/https.crt','-keystore',$tmpTrust,'-storetype','PKCS12','-storepass','changeit')
    Move-Item -LiteralPath $tmpTrust -Destination 'local/trust.p12' -Force
}
function Java-Argumentos {
    return @('-Duser.timezone=UTC', ('-Djavax.net.ssl.trustStore=' + (Join-Path $Root 'local/trust.p12')), '-Djavax.net.ssl.trustStorePassword=changeit')
}
function Arrancar-App {
    $argumentos = (Java-Argumentos) + @('-jar',$script:Jar)
    # Start-Process concatena argumentos. Cada argumento se delimita para admitir espacios en las rutas.
    $linea = (($argumentos | ForEach-Object { '"' + $_ + '"' }) -join ' ')
    return (Start-Process -FilePath $script:Java -ArgumentList $linea -WorkingDirectory $Root -RedirectStandardOutput (Join-Path $Root 'local/app-out.log') -RedirectStandardError (Join-Path $Root 'local/app-err.log') -PassThru -NoNewWindow)
}
function Esperar-App($Proceso) {
    # Compilar el verificador una sola vez para no repetir el compilador en cada intento.
    $javac = Join-Path (Split-Path -Parent $script:Java) 'javac.exe'
    Ejecutar $javac @('-encoding','UTF-8','-d',(Join-Path $Root 'local'),(Join-Path $Root 'tools/VerificarHttps.java'))
    $argsCheck = (Java-Argumentos) + @('-cp',(Join-Path $Root 'local'),'VerificarHttps')
    for ($i=0; $i -lt 60; $i++) {
        $Proceso.Refresh()
        if ($Proceso.HasExited) { throw 'Spring Boot se cerro. Revisa local/app-out.log y local/app-err.log.' }
        if (Probar $script:Java $argsCheck) { return }
        Start-Sleep -Seconds 2
    }
    Ejecutar $script:Java $argsCheck
}
function Cargar-Demo {
    $n = Sql-Escalar 'SELECT count(*) FROM consultor;'
    if ($n -eq '0') {
        Write-Host 'Cargando catalogo ficticio compatible con V5 (una sola vez).'
        Compose @('cp','tools/db-demo/datos_demo_catalogo_V5.sql','postgres:/tmp/grupo27-catalogo.sql')
        try { Compose @('exec','-T','postgres','psql','-X','-U','evaluaciones','-d','evaluaciones','-v','ON_ERROR_STOP=1','-f','/tmp/grupo27-catalogo.sql') }
        finally { Compose @('exec','-T','postgres','rm','-f','/tmp/grupo27-catalogo.sql') }
    } else { Write-Host 'La base ya contiene consultores. Se conservan los datos existentes.' }
    $v = Sql-Escalar "SELECT CASE WHEN (SELECT count(*) FROM flyway_schema_history WHERE success AND version IN ('1','2','3','4','5')) = 5 AND EXISTS (SELECT 1 FROM consultor WHERE lower(usuario)='consultor' AND activo) AND EXISTS (SELECT 1 FROM candidato) AND EXISTS (SELECT 1 FROM puesto) AND EXISTS (SELECT 1 FROM pregunta) THEN 'OK' ELSE 'ERROR' END;"
    if ($v -ne 'OK') { throw 'Falta el consultor activo, el catalogo o alguna migracion V1-V5. No se modificaron datos existentes.' }
}
function Guardar-Acceso {
    [IO.File]::WriteAllLines((Join-Path $Root 'local/ACCESO_CONSULTOR.txt'), [string[]]@('Credenciales locales de demostracion - no compartir', 'URL: https://localhost:8443', 'Usuario: CONSULTOR', "Contrasena: $env:LDAP_TEST_PASSWORD"), (New-Object Text.UTF8Encoding($false)))
}
function Mostrar-Acceso {
    Write-Host 'Pagina: https://localhost:8443' -ForegroundColor Cyan
    Write-Host 'Usuario: CONSULTOR'
    Write-Host "Contrasena: $env:LDAP_TEST_PASSWORD"
    Write-Host 'Copia guardada en Proyecto/local/ACCESO_CONSULTOR.txt. No compartir este archivo.'
}
function Detener-App($Proceso) {
    if ($Proceso) { $Proceso.Refresh(); if (!$Proceso.HasExited) { Stop-Process -Id $Proceso.Id -ErrorAction SilentlyContinue } }
}
