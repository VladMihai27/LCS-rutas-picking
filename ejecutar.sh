#!/bin/sh
# Uso: ./ejecutar.sh tests | experimentos | informe [plan.csv real.csv]
set -e
cd "$(dirname "$0")"

rm -rf out
javac -encoding UTF-8 -d out src/picking/*.java test/picking/*.java

case "${1:-experimentos}" in
  tests)        java -cp out picking.Tests ;;
  experimentos) java -cp out picking.Main ;;
  informe)      shift; java -cp out picking.Informe "$@" ;;
  *)            echo "Uso: ./ejecutar.sh [tests | experimentos | informe [plan.csv real.csv]]"; exit 1 ;;
esac
