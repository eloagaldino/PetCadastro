#!/bin/sh
# Recompila o projeto (Java 11+) e gera PetCadastro.jar
set -e
cd "$(dirname "$0")"
rm -rf out && mkdir -p out
javac --release 11 -encoding UTF-8 -d out $(find src -name "*.java")
CPJARS=$(ls lib/*.jar 2>/dev/null | tr '\n' ' ')
printf "Main-Class: gui.MainFrame\nClass-Path: %s\n" "$CPJARS" > manifest.txt
jar cfm PetCadastro.jar manifest.txt -C out .
rm -rf out manifest.txt
echo "OK: PetCadastro.jar gerado."
