#!/usr/bin/env bash
# Compila el proyecto sin necesidad de Maven (usa el driver de lib/).
set -euo pipefail
cd "$(dirname "$0")/.."
rm -rf out
mkdir -p out
javac -encoding UTF-8 -cp "lib/*" -d out $(find src/main/java -name '*.java' | sort)
cp -r src/main/resources/* out/
echo "Compilación terminada en out/"
