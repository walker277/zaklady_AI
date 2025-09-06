@echo off
REM Vytvoří složku bin, pokud ještě neexistuje
if not exist bin mkdir bin

REM Classpath: src + bin + všechny knihovny v lib/
set CP=src;bin;lib/*

REM Kompilace všech .java souborů ze složky src
javac -cp "%CP%" -encoding UTF-8 -d bin src\*.java
if errorlevel 1 (
    echo Chyba pri kompilaci!
    exit /b 1
)

REM Spuštění programu Main s knihovnami
java -cp "%CP%" Main %*
