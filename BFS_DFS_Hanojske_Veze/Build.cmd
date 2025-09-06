@echo off
REM Vytvoří složku bin, pokud ještě neexistuje
if not exist bin mkdir bin

REM Přeloží všechny .java soubory do složky bin
javac -encoding UTF-8 -cp ".\src" -d .\bin src\*.java

if %errorlevel% neq 0 (
    echo Chyba: Kompilace selhala.
    exit /b %errorlevel%
)

