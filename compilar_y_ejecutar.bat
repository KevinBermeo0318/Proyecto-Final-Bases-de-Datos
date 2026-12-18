@echo off
setlocal EnableExtensions EnableDelayedExpansion

cd /d "%~dp0"

if not defined JDK_HOME set "JDK_HOME=C:\Program Files\Java\jdk-21"
if not exist "%JDK_HOME%\bin\javac.exe" (
    echo No se encontro javac en "%JDK_HOME%\bin".
    echo Instala JDK 21 o configura la variable JDK_HOME.
    pause
    exit /b 1
)

if not exist "lib\mysql-connector-j-*.jar" (
    echo No se encontro el driver MySQL Connector/J en la carpeta lib.
    pause
    exit /b 1
)

if exist "bin" rmdir /s /q "bin"
if exist "bin" (
    echo No se pudo limpiar la carpeta bin.
    pause
    exit /b 1
)
mkdir "bin"
set "FUENTES="
for /r "src" %%F in (*.java) do set "FUENTES=!FUENTES! "%%F""

echo Compilando fuentes Java...
"%JDK_HOME%\bin\javac.exe" -encoding UTF-8 -cp "lib\*" -d "bin" !FUENTES!
if errorlevel 1 (
    echo.
    echo La compilacion fallo. Revisa los errores anteriores.
    pause
    exit /b 1
)

if /i "%~1"=="compile-only" (
    echo Compilacion correcta.
    exit /b 0
)

echo.
echo Compilacion correcta. Iniciando Centro Medico Salud Vital...
"%JDK_HOME%\bin\java.exe" -cp "bin;lib\*" ui.MainWindow
if errorlevel 1 (
    echo.
    echo La aplicacion termino con un error.
    pause
    exit /b 1
)

endlocal
