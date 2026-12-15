#!/usr/bin/env bash
set -euo pipefail
set +x

cd -- "$(dirname -- "${BASH_SOURCE[0]}")/.."

identificador=$(openssl rand -hex 8)
nombre="proyectofinal-it-$identificador"
base="tiendasw_it_$identificador"
POSTGRES_PASSWORD=$(openssl rand -hex 24)
SOFTW_DB_PASSWORD=$(openssl rand -hex 24)
export POSTGRES_PASSWORD SOFTW_DB_PASSWORD
export SOFTW_DB_USER=usrtiendasw
contenedor=

limpiar() {
    local resultado=$?
    if [[ -n "$contenedor" ]] && docker rm -f "$contenedor" >/dev/null; then
        printf 'Contenedor temporal eliminado: %s\n' "$nombre"
    elif [[ -n "$contenedor" ]]; then
        printf 'No se pudo eliminar el contenedor temporal %s.\n' "$nombre" >&2
        if ((resultado == 0)); then
            resultado=1
        fi
    fi
    exit "$resultado"
}

trap limpiar EXIT
trap 'exit 130' INT
trap 'exit 143' TERM

contenedor=$(docker create --name "$nombre" \
    --env POSTGRES_PASSWORD --env "POSTGRES_DB=$base" \
    --publish 127.0.0.1::5432 --tmpfs /var/lib/postgresql/data \
    postgres:16 -c lock_timeout=1500ms)
docker start "$contenedor" >/dev/null

for ((intento=0; intento<60; intento++)); do
    if docker exec "$contenedor" pg_isready -q -h 127.0.0.1 -U postgres -d "$base"; then
        break
    fi
    sleep 1
done
if ((intento == 60)); then
    printf 'PostgreSQL temporal no aceptó conexiones a tiempo.\n' >&2
    exit 1
fi

direccion=$(docker port "$contenedor" 5432/tcp)
if [[ ! "$direccion" =~ ^127\.0\.0\.1:([0-9]+)$ ]]; then
    printf 'No se pudo determinar el puerto local temporal.\n' >&2
    exit 1
fi
puerto=${BASH_REMATCH[1]}
export SOFTW_DB_URL="jdbc:postgresql://127.0.0.1:$puerto/$base"
export SOFTW_IT_BASE="$base"

printf 'Contenedor temporal %s, puerto %s\n' "$nombre" "$puerto"
docker exec "$contenedor" psql -X -qAt -U postgres -d "$base" -c 'SHOW server_version'
docker exec -i --env SOFTW_DB_PASSWORD "$contenedor" \
    psql -X -q -v ON_ERROR_STOP=1 -U postgres -d "$base" < database/creacion.sql
docker exec -i "$contenedor" \
    psql -X -q -v ON_ERROR_STOP=1 -U postgres -d "$base" < src/test/resources/catalogo-fixture.sql

mvn -B -Pintegracion clean verify
