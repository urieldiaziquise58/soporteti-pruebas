#!/usr/bin/env bash
# Uso:  bash git/subir-semana.sh 18 "lo que hice esta semana"
# Hace commit de todo lo nuevo, crea la etiqueta semana-NN y sube a GitHub.
[ -z "$2" ] && { echo 'Uso: bash git/subir-semana.sh NUMERO "mensaje"'; exit 1; }
git add .
git commit -m "Semana $1: $2"
git tag -f "semana-$1"
git push origin main --tags --force
