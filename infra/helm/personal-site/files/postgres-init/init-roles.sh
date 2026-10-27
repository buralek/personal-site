#!/bin/sh
# Runs once, from the Postgres image's entrypoint, on an empty data volume only.
# Changing a password or role later means deleting the volume.
#
# POSTGRES_USER is a superuser, so nothing connects as it except this script.
# The app gets its own role owning the database — Flyway migrates as the owner —
# and Grafana a read-only one, so a dashboard query can never write.
#
# Names and passwords arrive as psql variables, never spliced into SQL:
# :"x" quotes an identifier, :'x' a literal.
set -eu

psql -v ON_ERROR_STOP=1 --username "$POSTGRES_USER" --dbname postgres \
  -v app_db="$APP_DATABASE" \
  -v app_user="$APP_USER" \
  -v app_password="$APP_PASSWORD" \
  -v reader_user="$READER_USER" \
  -v reader_password="$READER_PASSWORD" <<'SQL'
CREATE ROLE :"app_user" LOGIN PASSWORD :'app_password';
CREATE DATABASE :"app_db" OWNER :"app_user";

CREATE ROLE :"reader_user" LOGIN PASSWORD :'reader_password';
GRANT CONNECT ON DATABASE :"app_db" TO :"reader_user";

\connect :"app_db"
GRANT USAGE ON SCHEMA public TO :"reader_user";
GRANT SELECT ON ALL TABLES IN SCHEMA public TO :"reader_user";
-- Tables Flyway creates later are readable without another grant.
ALTER DEFAULT PRIVILEGES FOR ROLE :"app_user" IN SCHEMA public
  GRANT SELECT ON TABLES TO :"reader_user";
SQL
