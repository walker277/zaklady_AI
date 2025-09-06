#!/bin/bash

# Vytvoří složku bin, pokud ještě neexistuje
mkdir -p bin

# Classpath: src + bin + všechny knihovny z lib/
CP="src:bin:lib/*"

# Kompilace všech .java souborů ze složky src
javac -cp "$CP" -encoding UTF-8 -d bin src/*.java
if [ $? -ne 0 ]; then
    echo "Chyba při kompilaci!"
    exit 1
fi

# Spuštění programu Main s knihovnami
java -cp "$CP" Main "$@"

