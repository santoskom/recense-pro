@echo off
chcp 65001 >nul
setlocal
cd /d "%~dp0"
REM Lance l'API Recense Pro pour le telephone : sans MySQL (base H2 dans data\), port 8080.
REM Java portable : au premier lancement, un JDK est telecharge dans le dossier jdk\ (rien n'est installe sur le PC).

set "JAVA_HOME=%~dp0jdk"
if not exist "%JAVA_HOME%\bin\java.exe" (
  set "JV=21"
  set "ARCH=x64"
  if /i not "%PROCESSOR_ARCHITECTURE%"=="AMD64" if /i not "%PROCESSOR_ARCHITEW6432%"=="AMD64" (
    set "JV=17"
    set "ARCH=x86"
  )
  call :telecharger
  if not exist "%JAVA_HOME%\bin\java.exe" (
    echo.
    echo ECHEC du telechargement de Java. Verifiez la connexion Internet puis relancez.
    pause
    exit /b 1
  )
)
set "PATH=%JAVA_HOME%\bin;%PATH%"
"%JAVA_HOME%\bin\java.exe" -version

echo.
echo === Adresse a saisir dans l'application (bouton "Serveur") ===
for /f "tokens=2 delims=:" %%a in ('ipconfig ^| findstr /c:"IPv4"') do for /f "tokens=*" %%b in ("%%a") do echo    http://%%b:8080/
echo (prendre celle du Wi-Fi, en general 192.168.x.x, sans espace)
echo.
REM Ouvre le port 8080 dans le pare-feu Windows (seulement si le script est lance en administrateur)
netsh advfirewall firewall add rule name="Recense Pro API 8080" dir=in action=allow protocol=TCP localport=8080 >nul 2>&1
echo Premier lancement : Maven telecharge ses dependances, compter 2 a 5 minutes.
echo Attendre le message "Tomcat started on port 8080", puis utiliser l'application.
echo.
call "%~dp0mvnw.cmd" spring-boot:run -Dspring-boot.run.profiles=h2
pause
exit /b 0

:telecharger
echo Telechargement de Java %JV% portable (%ARCH%, environ 190 Mo, une seule fois)...
powershell -NoProfile -ExecutionPolicy Bypass -Command ^
  "$ErrorActionPreference='Stop'; $ProgressPreference='SilentlyContinue';" ^
  "[Net.ServicePointManager]::SecurityProtocol=[Net.SecurityProtocolType]::Tls12;" ^
  "$url='https://api.adoptium.net/v3/binary/latest/%JV%/ga/windows/%ARCH%/jdk/hotspot/normal/eclipse';" ^
  "Invoke-WebRequest -Uri $url -OutFile 'jdk.zip' -UseBasicParsing;" ^
  "Expand-Archive -Path 'jdk.zip' -DestinationPath 'jdk-tmp' -Force;" ^
  "Move-Item -Path (Get-ChildItem 'jdk-tmp' | Select-Object -First 1).FullName -Destination 'jdk';" ^
  "Remove-Item 'jdk.zip','jdk-tmp' -Recurse -Force"
exit /b 0
