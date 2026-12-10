@echo off
setlocal EnableExtensions DisableDelayedExpansion
cd /d "%~dp0"
set "BACKEND_CA=%~dp0..\api\local\https.crt"
if not exist "%BACKEND_CA%" (
  echo Falta el certificado de Spring Boot. Ejecuta api\INSTALAR.cmd primero.
  exit /b 1
)
if not exist "node_modules\next\package.json" (
  echo Faltan dependencias. Ejecuta npm ci en frontend.
  exit /b 1
)
set "NODE_EXTRA_CA_CERTS=%BACKEND_CA%"
set "TRUST_STORES=system"
if exist "certificates\localhost-key.pem" if exist "certificates\localhost.pem" goto iniciar

rem Usar mkcert instalado o el binario que descarga Next.js en Windows x64.
set "MKCERT=%LOCALAPPDATA%\mkcert\mkcert-v1.4.4-windows-amd64.exe"
where mkcert.exe >nul 2>&1
if not errorlevel 1 set "MKCERT=mkcert.exe"
if "%MKCERT%"=="mkcert.exe" goto generar
if exist "%MKCERT%" goto generar
if /i not "%PROCESSOR_ARCHITECTURE%"=="AMD64" (
  echo Instala mkcert para tu arquitectura y agregalo al PATH.
  exit /b 1
)
echo Se necesita mkcert para generar certificados HTTPS locales.
choice /C SN /N /M "Descargar mkcert v1.4.4 desde su repositorio oficial? [S/N] "
if errorlevel 2 exit /b 1
if not exist "%LOCALAPPDATA%\mkcert" mkdir "%LOCALAPPDATA%\mkcert"
powershell -NoProfile -Command "$ErrorActionPreference='Stop'; Invoke-WebRequest -UseBasicParsing -Uri 'https://github.com/FiloSottile/mkcert/releases/download/v1.4.4/mkcert-v1.4.4-windows-amd64.exe' -OutFile ($env:MKCERT + '.tmp'); Move-Item -LiteralPath ($env:MKCERT + '.tmp') -Destination $env:MKCERT -Force"
if errorlevel 1 exit /b 1

:generar
if not exist "certificates" mkdir "certificates"
echo mkcert puede pedir autorizacion para confiar en su CA local de desarrollo.
"%MKCERT%" -install
if errorlevel 1 exit /b 1
"%MKCERT%" -key-file "certificates\localhost-key.pem" -cert-file "certificates\localhost.pem" localhost 127.0.0.1 ::1
if errorlevel 1 exit /b 1
if not exist "certificates\localhost-key.pem" exit /b 1
if not exist "certificates\localhost.pem" exit /b 1

:iniciar
 echo Iniciando Next.js en https://localhost:3000
call npm run dev -- --hostname localhost --port 3000 --experimental-https --experimental-https-key certificates/localhost-key.pem --experimental-https-cert certificates/localhost.pem --experimental-https-ca "%BACKEND_CA%"
exit /b %errorlevel%
