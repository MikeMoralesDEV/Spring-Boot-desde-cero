# Postman · Ejemplos completos para P3

Arranca la aplicación y la base aislada siguiendo el [README](README.md). Estos ejemplos usan `http://localhost:8080`; adapta el puerto si lo has cambiado. Son peticiones separadas creadas con **New → HTTP** y ejecutadas con **Send**, en orden. No son comandos para una consola.

## Preparar Postman

1. Crea y selecciona un Environment con estas variables:

   | Variable | Valor inicial |
   |---|---|
   | `baseUrl` | `http://localhost:8080` |
   | `csrf` | vacío |
   | `especieId` | vacío |
   | `animalId` | vacío |

2. Deja activo el gestor de cookies de Postman. En **Cookies**, revisa las cookies de `localhost`. Si ya hay una sesión de esta práctica, ciérrala o elimina sus cookies para empezar. No añadas manualmente `Cookie` ni uses Authorization.
3. Las escrituras requieren una fila en **Headers** con clave `X-CSRF-TOKEN` y valor `{{csrf}}`; para los cuerpos JSON selecciona **Body → raw → JSON**. Una variable se sustituye por su valor al enviar.

## 1. Sin autenticación y obtención de CSRF

`GET {{baseUrl}}/api/animales` → **401**:

```json
{"mensaje":"Autenticación requerida"}
```

`GET {{baseUrl}}/api/csrf` → **200**, por ejemplo:

```json
{"headerName":"X-CSRF-TOKEN","token":"valor-distinto-en-cada-entorno"}
```

Copia el `token` real completo en la variable `csrf`. Postman guarda la cookie `JSESSIONID` recibida. Token y cookie pertenecen a la misma sesión: no copies el ejemplo literal.

## 2. Entrar como encargado

`POST {{baseUrl}}/api/login`:

* **Headers:** `X-CSRF-TOKEN: {{csrf}}`.
* **Body → x-www-form-urlencoded:** dos filas: `username` = `encargado`, `password` = `encargado-demo`.

Respuesta **200** `{"mensaje":"Sesión iniciada"}`. Postman recibe un identificador de sesión nuevo. Contraseña errónea → **401**; sin token o con token incorrecto → **403**. Tras un intento fallido puedes pedir otra vez CSRF y copiarlo antes de reintentar.

**Obligatorio tras entrar:** `GET {{baseUrl}}/api/csrf` y sustituye `csrf` por el nuevo `token`. El token anterior ya no vale después del login. Utiliza esta nueva cabecera en todos los POST, PUT y DELETE siguientes.

## 3. Especies y animales

1. `GET {{baseUrl}}/api/especies` → **200** con página; si la base es nueva, `contenido` es `[]`.
2. `POST {{baseUrl}}/api/especies`, cabecera CSRF y cuerpo:

   ```json
   {"nombre":"Perro"}
   ```

   → **201**, por ejemplo `{"id":1,"nombre":"Perro"}` y `Location`. Copia el **id real** de la respuesta en `especieId`, aunque sea diferente de 1.
3. `POST {{baseUrl}}/api/animales`, cabecera CSRF y cuerpo:

   ```json
   {"nombre":"Luna","edad":3,"especieId":{{especieId}}}
   ```

   → **201**, por ejemplo `{"id":1,"nombre":"Luna","edad":3,"especie":{"id":1,"nombre":"Perro"}}`. Copia el id real del **animal** en `animalId`. Las variables numéricas no llevan comillas.
4. `GET {{baseUrl}}/api/especies/{{especieId}}` y `GET {{baseUrl}}/api/animales/{{animalId}}` → **200**. `GET {{baseUrl}}/api/animales?nombre=Lu&especieId={{especieId}}&pagina=0&tamano=10&ordenar=edad&direccion=asc` → página filtrada. También: `GET {{baseUrl}}/api/especies?nombre=Per&pagina=0&tamano=10&ordenar=nombre&direccion=asc`.
5. `PUT {{baseUrl}}/api/especies/{{especieId}}`, cabecera CSRF y cuerpo `{"nombre":"Can"}` → **200**.
6. `PUT {{baseUrl}}/api/animales/{{animalId}}`, cabecera CSRF y cuerpo `{"nombre":"Sol","edad":4,"especieId":{{especieId}}}` → **200**. PUT necesita todos los campos de entrada.
7. `DELETE {{baseUrl}}/api/especies/{{especieId}}`, cabecera CSRF → **409** mientras exista el animal relacionado.
8. Prueba `DELETE {{baseUrl}}/api/animales/{{animalId}}` **sin** la cabecera CSRF → **403**, no se borra. Añade `X-CSRF-TOKEN: {{csrf}}` y repite → **204**. Después `DELETE {{baseUrl}}/api/especies/{{especieId}}`, con la misma cabecera → **204**.

## 4. Logout, 401 y 403 por rol

1. `POST {{baseUrl}}/api/logout`, cabecera `X-CSRF-TOKEN: {{csrf}}`, sin cuerpo → **200**. Sin token válido responde **403** y no cierra sesión. La cookie anterior queda invalidada.
2. `GET {{baseUrl}}/api/animales` → **401**.
3. `GET {{baseUrl}}/api/csrf`; guarda el nuevo token en `csrf`.
4. `POST {{baseUrl}}/api/login`, cabecera CSRF, **Body → x-www-form-urlencoded**: `username` = `lectora`, `password` = `lectora-demo` → **200**.
5. `GET {{baseUrl}}/api/csrf`; reemplaza `csrf` por el nuevo token posterior al login.
6. `GET {{baseUrl}}/api/animales` → **200**. `POST {{baseUrl}}/api/especies`, cabecera `X-CSRF-TOKEN: {{csrf}}` y cuerpo `{"nombre":"Gato"}` → **403** por falta de rol. Así se distingue de un 403 por CSRF ausente.
7. `POST {{baseUrl}}/api/logout` con ese token → **200**; un GET protegido vuelve a **401**.

Postman comparte cookies por dominio entre pestañas y environments: abrir otra pestaña **no** crea otro usuario. Para alternar, haz logout y repite CSRF/login/CSRF. Si usas perfiles o instalaciones de Postman con almacenes de cookies independientes, guarda un token por cada sesión: no intercambies cookies ni tokens. Usa siempre el mismo host; `localhost` y `127.0.0.1` no comparten cookies. Tras reiniciar servidor o caducar sesión repite el flujo completo.
