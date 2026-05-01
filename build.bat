@echo off
setlocal

set "APP_DIR=c:\xampp\tomcat\webapps\banking"
set "SRC_DIR=%APP_DIR%\src"
set "WEBINF_DIR=%APP_DIR%\WEB-INF"
set "CLASSES_DIR=%WEBINF_DIR%\classes"
set "LIB_DIR=%WEBINF_DIR%\lib"

echo Creating directories...
if not exist "%CLASSES_DIR%" mkdir "%CLASSES_DIR%"
if not exist "%LIB_DIR%" mkdir "%LIB_DIR%"

echo Downloading MySQL Connector...
if not exist "%LIB_DIR%\mysql-connector-j-8.0.33.jar" (
    powershell -Command "Invoke-WebRequest -Uri 'https://repo1.maven.org/maven2/com/mysql/mysql-connector-j/8.0.33/mysql-connector-j-8.0.33.jar' -OutFile '%LIB_DIR%\mysql-connector-j-8.0.33.jar'"
)

echo Compiling Java source files...
:: Note: Requires JDK bin in PATH and Tomcat's servlet-api.jar
set "CLASSPATH=%LIB_DIR%\mysql-connector-j-8.0.33.jar;c:\xampp\tomcat\lib\servlet-api.jar"

dir /s /B "%SRC_DIR%\*.java" > sources.txt
javac -d "%CLASSES_DIR%" -cp "%CLASSPATH%" @sources.txt
del sources.txt

echo Build complete!
pause
