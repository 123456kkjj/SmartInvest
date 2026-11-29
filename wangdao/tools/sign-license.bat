@echo off
setlocal
rem Sign an offline license code (vendor side).
rem Usage: sign-license.bat <machineCode> [customer] [days, 0=permanent] [licenseId]
if "%~1"=="" (
  echo Usage: sign-license.bat ^<machineCode^> [customer] [days^, 0=permanent] [licenseId]
  echo Private key default: ..\..\license-keys\license-private.pem
  echo Override with environment variable LICENSE_PRIVATE_KEY.
  exit /b 1
)
set MC=%~1
set CUST=%~2
set DAYS=%~3
rem Shorthand: sign-license.bat ^<machineCode^> ^<days^>
if "%DAYS%"=="" (
  echo(%CUST%| findstr /r "^[0-9][0-9]*$" >nul
  if not errorlevel 1 (
    set "DAYS=%CUST%"
    set "CUST=-"
  )
)
if "%CUST%"=="" set CUST=-
if "%DAYS%"=="" set DAYS=3
set LIC=%~4
if "%LIC%"=="" set LIC=LIC-%RANDOM%%RANDOM%
echo Customer=%CUST% Days=%DAYS%

set WANGDAO=%~dp0..
set PROJECT=%~dp0..\..
cd /d "%WANGDAO%"

if not exist target\classes (
  echo [ERROR] Not compiled. Run in wangdao dir: mvn -q -DskipTests compile
  exit /b 1
)
if not exist target\dependency (
  echo Preparing dependencies for the first run...
  call mvn -q dependency:copy-dependencies -DoutputDirectory=target/dependency
)
if "%LICENSE_PRIVATE_KEY%"=="" set LICENSE_PRIVATE_KEY=%PROJECT%\..\license-keys\license-private.pem
if not exist "%LICENSE_PRIVATE_KEY%" (
  echo [ERROR] Private key not found: %LICENSE_PRIVATE_KEY%
  echo Generate it with gen-keys.bat, or set LICENSE_PRIVATE_KEY.
  exit /b 1
)

java -cp "target\classes;target\dependency\*" com.grgbanking.wangdao.base.license.tool.LicenseGenerator "%LICENSE_PRIVATE_KEY%" "%MC%" "%CUST%" %DAYS% "%LIC%"
endlocal

