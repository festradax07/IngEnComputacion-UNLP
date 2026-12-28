#!/usr/bin/env bash
# P6 ej. 3 - Prueba de la API con curl (equivalente a la colección de Postman).
# Uso: ./probar-api.sh [URL base]   (por defecto http://localhost:8080/usuarios-rest/api)
API="${1:-http://localhost:8080/usuarios-rest/api}"
JSON='Content-Type: application/json'

paso() { echo; echo "===== $1"; }

paso "Listado de todos los usuarios: GET /usuarios"
curl -s -i "$API/usuarios" | sed -n '1p;$p'

paso "Listado filtrado: GET /usuarios?perfil=PERSONAL_SALUD"
curl -s "$API/usuarios?perfil=PERSONAL_SALUD"; echo

paso "Consulta por id: GET /usuarios/1"
curl -s -i "$API/usuarios/1" | sed -n '1p;$p'

paso "Alta: POST /usuarios  (esperado 201 + Location)"
curl -s -i -X POST -H "$JSON" "$API/usuarios" -d '{
  "dni": "35123456", "apellido": "Estrada", "nombres": "Francisco",
  "domicilio": "Calle 1 N° 100, La Plata", "genero": "Masculino",
  "email": "fran@mail.com", "perfil": "PERSONAL_SALUD"}' | grep -E "^HTTP|^Location|^\{" | tr -d '\r'

paso "Alta con DNI repetido (esperado 409)"
curl -s -i -X POST -H "$JSON" "$API/usuarios" -d '{"dni":"35123456","apellido":"X","nombres":"Y","email":"x@y.com"}' | sed -n '1p;$p'

paso "Alta inválida (esperado 400)"
curl -s -i -X POST -H "$JSON" "$API/usuarios" -d '{"dni":"abc"}' | sed -n '1p;$p'

paso "Modificación: PUT /usuarios/4"
curl -s -i -X PUT -H "$JSON" "$API/usuarios/4" -d '{
  "dni": "35123456", "apellido": "Estrada", "nombres": "Francisco J.",
  "domicilio": "Calle 2 N° 200, Berisso", "genero": "Masculino",
  "email": "fran@mail.com", "perfil": "PERSONAL_SALUD", "habilitado": false}' | sed -n '1p;$p'

paso "Habilitación: PATCH /usuarios/4 {\"habilitado\": true}"
curl -s -i -X PATCH -H "$JSON" "$API/usuarios/4" -d '{"habilitado": true}' | sed -n '1p;$p'

paso "Baja: DELETE /usuarios/4  (esperado 204)"
curl -s -i -X DELETE "$API/usuarios/4" | sed -n '1p'

paso "Consulta de un usuario borrado (esperado 404)"
curl -s -i "$API/usuarios/4" | sed -n '1p;$p'

paso "Pre-flight CORS: OPTIONS /usuarios/1 desde Angular (localhost:4200)"
curl -s -i -X OPTIONS -H "Origin: http://localhost:4200" -H "Access-Control-Request-Method: PUT" \
     -H "Access-Control-Request-Headers: content-type" "$API/usuarios/1" | grep -iE "^HTTP|^access-control" | tr -d '\r'
