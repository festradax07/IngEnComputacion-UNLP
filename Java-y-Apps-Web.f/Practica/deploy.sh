#!/usr/bin/env bash
# Compila todas las prácticas Java y copia los WAR a ./deploy (que Tomcat despliega).
set -euo pipefail
cd "$(dirname "$0")"
mkdir -p deploy
for p in practica1-servlets practica2-compras practica3-pruebas practica4-jpa practica6-rest; do
  [ -f "$p/pom.xml" ] || continue
  echo "==> $p"
  (cd "$p" && mvn -q -B package -DskipTests)
  cp "$p"/target/*.war deploy/
done
ls deploy
