@echo off
rem Uso: ejecutar tests | experimentos | informe [plan.csv real.csv]
setlocal
cd /d "%~dp0"

if exist out rmdir /s /q out
javac -encoding UTF-8 -d out src\picking\*.java test\picking\*.java
if errorlevel 1 exit /b 1

set ACCION=%~1
if "%ACCION%"=="" set ACCION=experimentos

if /i "%ACCION%"=="tests"        ( java -cp out picking.Tests & exit /b %errorlevel% )
if /i "%ACCION%"=="experimentos" ( java -cp out picking.Main & exit /b %errorlevel% )
if /i "%ACCION%"=="informe"      ( java -cp out picking.Informe %2 %3 & exit /b %errorlevel% )

echo Uso: ejecutar [tests ^| experimentos ^| informe [plan.csv real.csv]]
exit /b 1
