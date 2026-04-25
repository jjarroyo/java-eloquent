@echo off
setlocal

:: Configuracion de rutas
:: (Java se toma del sistema segun configuracion del PC)
set MAVEN_HOME=C:\Users\JORGE\Desktop\Java\maven-3.9.15
set PATH=%MAVEN_HOME%\bin;%PATH%

echo ==============================================
echo   JavaEloquent ORM
echo ==============================================
echo.
echo   [1] Lanzar Demo Visual (JavaFX)
echo   [2] Compilar Libreria (JAR)
echo   [3] Compilar Todo (Library + Demo)
echo.

if "%1"=="demo" goto DEMO
if "%1"=="build" goto BUILD
if "%1"=="all" goto ALL

set /p opcion=Selecciona una opcion (1/2/3): 
if "%opcion%"=="1" goto DEMO
if "%opcion%"=="2" goto BUILD
if "%opcion%"=="3" goto ALL
echo Opcion no valida.
goto END

:DEMO
echo.
echo  Compilando libreria...
call mvn -pl library install -q
if %ERRORLEVEL% NEQ 0 (
    echo  Error al compilar la libreria.
    pause
    exit /b %ERRORLEVEL%
)
echo  Lanzando Demo Visual...
echo.
call mvn -pl demo javafx:run
goto END

:BUILD
echo.
echo  Compilando libreria...
call mvn -pl library package
if %ERRORLEVEL% EQU 0 (
    echo.
    echo  Libreria compilada exitosamente.
    echo    JAR: library\target\java-eloquent-1.0.0.jar
) else (
    echo  Error al compilar.
)
goto END

:ALL
echo.
echo  Compilando todo el proyecto...
call mvn clean compile
if %ERRORLEVEL% EQU 0 (
    echo.
    echo  Compilacion exitosa.
) else (
    echo  Error al compilar.
)
goto END

:END
pause
