@echo off
setlocal
if "%DB_HOST%"=="" set DB_HOST=127.0.0.1
if "%DB_PORT%"=="" set DB_PORT=3306
if "%DB_NAME%"=="" set DB_NAME=icpc_lab
if "%DB_USER%"=="" set DB_USER=root
if "%DB_PASSWORD%"=="" set DB_PASSWORD=xyw0509xyw
if "%SERVER_PORT%"=="" set SERVER_PORT=8080
if not exist target\icpc-lab.jar (
  echo [INFO] target/icpc-lab.jar not found, building...
  call mvn -DskipTests package
  if errorlevel 1 exit /b 1
)
echo [INFO] Starting ICPC Lab on port %SERVER_PORT% (MySQL %DB_HOST%:%DB_PORT%/%DB_NAME%)
java -jar target\icpc-lab.jar
