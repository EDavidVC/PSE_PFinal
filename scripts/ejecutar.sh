#!/usr/bin/env bash
# Compila y ejecuta la aplicación de escritorio.
set -euo pipefail
cd "$(dirname "$0")/.."
bash scripts/compilar.sh
java -cp "out:lib/*" pe.davidvelz.minimarket.Main
