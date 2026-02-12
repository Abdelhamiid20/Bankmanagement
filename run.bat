@echo off
setlocal
title Bank System Management - Secure Login
mode con cols=100 lines=30
color 0B

:: --- CONFIGURATION DES CHEMINS ---
set "SRC_DIR=src"
set "LIB_DIR=lib/*"
set "OUT_DIR=out"
set "MAIN_CLASS=bank.gui.LoginFrame"

echo ==========================================================================
echo               BANK SYSTEM - COMPILATION ET SECURITE
echo ==========================================================================

:: 1. Nettoyage du dossier de sortie
echo [!] Nettoyage du dossier "%OUT_DIR%"...
if exist "%OUT_DIR%" rmdir /s /q "%OUT_DIR%"
mkdir "%OUT_DIR%"

:: 2. Recherche et Compilation
echo [.] Recherche des fichiers sources (.java)...
dir /s /b "%SRC_DIR%\*.java" > sources.txt

echo [.] Compilation en cours (Encodage UTF-8)...
:: Compilation de tous les packages (gui, dao, service, util)
javac -encoding UTF-8 -d "%OUT_DIR%" -cp "%LIB_DIR%" @sources.txt

if %ERRORLEVEL% neq 0 (
    echo.
    echo [X] ERREUR : La compilation a echoue !
    del sources.txt
    pause
    exit /b
)

:: --- NOUVEAU : Copie des fichiers non-java (images, config, etc.) ---
:: Si tu as des images dans src, cette ligne les déplace dans out pour qu'elles soient visibles
xcopy /s /q /y /i "%SRC_DIR%\*.png" "%OUT_DIR%" >nul 2>&1
xcopy /s /q /y /i "%SRC_DIR%\*.jpg" "%OUT_DIR%" >nul 2>&1

del sources.txt
echo [OK] Compilation terminee avec succes.

:: 3. Exécution de l'application
echo [>] Lancement de l'ecran de connexion...
echo --------------------------------------------------------------------------

:: Lancement avec le dossier 'out' et les librairies (FlatLaf, JDBC Connector)
java -Dfile.encoding=UTF-8 -cp "%OUT_DIR%;%LIB_DIR%" %MAIN_CLASS%

if %ERRORLEVEL% neq 0 (
    echo.
    echo [X] L'application s'est arretee anormalement.
)

echo --------------------------------------------------------------------------
echo [!] Session terminee.
pause