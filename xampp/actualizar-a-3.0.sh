#!/usr/bin/env bash
# Actualización segura 2.0 -> 3.0 (Linux/macOS, p. ej. LAMPP). No recrea la base.
set -euo pipefail
DIR="$(cd "$(dirname "$0")" && pwd)"
MYSQL_BIN="${MYSQL_BIN:-/opt/lampp/bin}"
DEST="${DEST:-/opt/lampp/htdocs/soporteti}"
COPIA="$DIR/backup-soporteti-$(date +%Y%m%d-%H%M%S).sql"
"$MYSQL_BIN/mysqldump" -u root --default-character-set=utf8mb4 soporteti > "$COPIA"
echo "Copia creada: $COPIA"
mkdir -p "$DEST" && cp -r "$DIR/soporteti/." "$DEST/"
"$MYSQL_BIN/mysql" -u root --default-character-set=utf8mb4 < "$DIR/migrations/001_fundacion_rbac_auditoria.sql" \
  || { echo "Falló la migración. Restaure con: mysql -u root soporteti < $COPIA"; exit 1; }
"$MYSQL_BIN/mysql" -u root --default-character-set=utf8mb4 < "$DIR/migrations/003_funciones_v3.sql" \
  || { echo "Falló la migración 003. Restaure con: mysql -u root soporteti < $COPIA"; exit 1; }
echo "Migración aplicada. Verifique con migrations/001_verificacion.sql"
