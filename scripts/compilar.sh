#!/usr/bin/env bash
# Compila el proyecto sin necesidad de Maven (usa el driver de lib/).
# Compila a out/production/proyecto final para coincidir con la estructura de IntelliJ.
set -euo pipefail
cd "$(dirname "$0")/.."
rm -rf out
mkdir -p out/production/proyecto\ final
javac -encoding UTF-8 -cp "lib/*" -d "out/production/proyecto final" $(find src/main/java -name '*.java' | sort)
cp -r src/main/resources/* "out/production/proyecto final/"
echo "Compilación terminada en out/production/proyecto final/"
