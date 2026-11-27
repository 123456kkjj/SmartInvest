@echo off
setlocal
rem Generate RSA key pair (run once). Public key goes into backend; keep private key safe and never commit it.
set PROJECT=%~dp0..\..
set OUT=%~1
if "%OUT%"=="" set OUT=%PROJECT%\..\license-keys
cd /d "%~dp0.."
if not exist target\classes (
  echo [ERROR] Not compiled. Run in wangdao dir: mvn -q -DskipTests compile
  exit /b 1
)
java -cp "target\classes" com.grgbanking.wangdao.base.license.tool.LicenseKeyGenerator "%OUT%"
endlocal
