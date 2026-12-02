@echo off
title Microservicio TEQMED SpA - TeqRuta (Puerto 8080)
color 0B

echo ==================================================================
echo        MICROSERVICIO REST TEQMED SpA - SISTEMA TEQRUTA
echo           Desarrollo de Aplicaciones Moviles (DSY1105)
echo ==================================================================
echo.

set JAVA_EXE="C:\Program Files\Android\Android Studio\jbr\bin\java.exe"

if not exist %JAVA_EXE% (
    set JAVA_EXE=java
)

set ADB_EXE="%LOCALAPPDATA%\Android\Sdk\platform-tools\adb.exe"
if exist %ADB_EXE% (
    %ADB_EXE% reverse tcp:8080 tcp:8080 >nul 2>&1
)

echo Iniciando microservicio con Java Runtime...
echo Archivo: backend-teqruta-springboot\src\main\java\cl\teqmed\teqruta\ServidorMicroservicioTeqRuta.java
echo.

%JAVA_EXE% "backend-teqruta-springboot\src\main\java\cl\teqmed\teqruta\ServidorMicroservicioTeqRuta.java"

if %ERRORLEVEL% NEQ 0 (
    echo.
    echo [ERROR] No se pudo iniciar el microservicio.
    pause
)
