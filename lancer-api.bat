@echo off
chcp 65001 >nul
REM Lance l'API Recense Pro pour le telephone : sans MySQL (base H2 dans data\), port 8080.
REM Prerequis : un JDK 17 ou plus (verifier avec : java -version).
echo.
echo === Adresse a saisir dans l'application (bouton "Serveur") ===
for /f "tokens=2 delims=:" %%a in ('ipconfig ^| findstr /c:"IPv4"') do echo    http://%%a:8080/
echo (prendre celle du Wi-Fi, en general 192.168.x.x, sans espace)
echo.
REM Ouvre le port 8080 dans le pare-feu Windows (ne marche que si le script est lance en administrateur)
netsh advfirewall firewall add rule name="Recense Pro API 8080" dir=in action=allow protocol=TCP localport=8080 >nul 2>&1
call "%~dp0mvnw.cmd" spring-boot:run -Dspring-boot.run.profiles=h2
pause
