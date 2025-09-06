@echo off
REM Vytvoří složku bin, pokud ještě neexistuje
if not exist bin mkdir bin

REM Kompilace všech .java souborů ze složky src
javac -cp src -encoding UTF-8 -d bin src\*.java
if errorlevel 1 (
    echo Chyba pri kompilaci!
    exit /b 1
)

REM Spuštění programu Main
java -cp bin Main %*
