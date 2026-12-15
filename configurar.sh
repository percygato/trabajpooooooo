#!/usr/bin/env bash
# Crea el archivo .env (no se sube a GitHub).
set -euo pipefail
cd "$(dirname "$0")"

codificar() { node -e 'process.stdout.write(encodeURIComponent(process.argv[1]))' -- "$1"; }

read -rsp "Contraseña de MongoDB Atlas (usuario percygato24_db_user): " CLAVE; echo
echo "Token gratuito de apisperu.com (deja vacío para probar en modo DEMO)"
read -rsp "Token: " TOKEN; echo
ADMIN=""
while [ "${#ADMIN}" -lt 8 ]; do
  read -rsp "Elige la contraseña del administrador del sistema (mín. 8): " ADMIN; echo
done

PROVEEDOR=apisperu
[ -z "$TOKEN" ] && PROVEEDOR=demo

umask 077
{
  printf 'MONGODB_URI=mongodb+srv://percygato24_db_user:%s@cluster0.sb2gt0h.mongodb.net/cna?retryWrites=true&w=majority\n' "$(codificar "$CLAVE")"
  printf 'DNI_PROVIDER=%s\n' "$PROVEEDOR"
  printf 'DNI_TOKEN=%s\n' "$TOKEN"
  printf 'ADMIN_USER=admin\n'
  printf 'ADMIN_PASSWORD=%s\n' "${ADMIN//\\/\\\\}"
} > .env
echo "Listo. Ahora ejecuta: bash iniciar.sh   (modo de DNI: $PROVEEDOR)"
