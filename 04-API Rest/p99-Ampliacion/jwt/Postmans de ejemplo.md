# Postman · ejemplo JWT

Este archivo guía una prueba manual. El servidor debe estar ejecutándose en `http://localhost:8080` y Postman debe enviar peticiones solo al equipo local.

## 1. Preparar variables

En Postman crea un Environment llamado `JWT local`, añade estas variables y selecciónalo arriba a la derecha:

| Variable | Valor inicial | Significado |
|---|---|---|
| `baseUrl` | `http://localhost:8080` | Dirección local de la aplicación |
| `accessToken` | (vacío) | Aquí guardarás manualmente el token de login |

`{{baseUrl}}` y `{{accessToken}}` son referencias a variables de Postman, **no texto literal para enviar**. No guardes `JWT_SECRET` en Postman: Postman no firma tokens ni necesita conocer la clave del servidor.

## 2. Login: pedir un token

Crea una petición **POST**:

```text
{{baseUrl}}/api/login
```

En **Headers**, añade:

| Key | Value |
|---|---|
| `Content-Type` | `application/json` |

En **Body → raw → JSON**, pega exactamente:

```json
{
  "username": "estudiante",
  "password": "estudiante-demo"
}
```

Pulsa **Send**. Con las credenciales de demostración la respuesta es `200 OK`, con una forma como esta (el token es distinto en cada login):

```json
{
  "accessToken": "<TOKEN_DEVUELTO_POR_EL_SERVIDOR>",
  "tokenType": "Bearer",
  "expiresIn": 300
}
```

`<TOKEN_DEVUELTO_POR_EL_SERVIDOR>` es un placeholder explicativo, no un token válido. Selecciona solo el texto real de `accessToken` de la respuesta, cópialo, abre el Environment `JWT local` y pégalo en el valor **Current value** de `accessToken`. No copies comillas, espacios ni el placeholder. Así el token se guarda manualmente en Postman, no mediante scripts.

Prueba una contraseña incorrecta repitiendo el login con otro valor: la respuesta será `401 Unauthorized` y el cuerpo indicará que las credenciales no son válidas. No reemplaces tu variable `accessToken` por el texto de error; bórrala si quieres probar después la petición sin token.

## 3. Acceder con el token

Crea una petición **GET**:

```text
{{baseUrl}}/api/privado
```

En **Headers**, añade:

| Key | Value |
|---|---|
| `Authorization` | `Bearer {{accessToken}}` |

Pulsa **Send**. Debes obtener `200 OK`, por ejemplo:

```json
{
  "mensaje": "Has presentado un token válido.",
  "usuario": "estudiante",
  "roles": ["ESTUDIANTE"]
}
```

En la cabecera, `Bearer ` es texto fijo y `{{accessToken}}` se sustituye por el valor de tu Environment. No pegues el token en el cuerpo, una URL ni una cookie.

## 4. Comprobar los rechazos

- **Sin token:** elimina temporalmente la cabecera `Authorization` o su valor y repite `GET {{baseUrl}}/api/privado`. Respuesta esperada: `401 Unauthorized` con `{"error":"Autenticación requerida"}`. Luego restaura la cabecera.
- **Firma incorrecta:** copia el token actual en un editor local, localiza sus tres partes separadas por puntos y cambia el **primer carácter de la tercera parte** (`signature`) por `A`; si ya es `A`, cámbialo por `B`. Pega el token modificado en `accessToken` y envía el GET: respuesta esperada `401 Unauthorized`. Vuelve a pegar el token original después. No uses un servicio web para inspeccionar o modificar el token.
- **Token caducado:** elimina el token de Postman y en PowerShell detén el servidor con `Ctrl+C`. En esa misma ventana establece `$env:JWT_TTL_SECONDS = '5'`, conserva la clave y vuelve a arrancar `.\mvnw.cmd spring-boot:run`. Haz login, copia el nuevo token y espera al menos seis segundos antes de hacer el GET. Debe responder `401 Unauthorized`. Reinicia luego sin `JWT_TTL_SECONDS` (o elimínala con `Remove-Item Env:JWT_TTL_SECONDS`) para recuperar los 300 segundos predeterminados.
- **Método no habilitado:** envía `POST {{baseUrl}}/api/privado` con el token válido. Respuesta esperada: `403 Forbidden`, porque la API solo autoriza GET para esa ruta.

En todos los rechazos, revisa el estado HTTP y el JSON, no solo el texto que muestra Postman. Al final borra `accessToken` del Environment; esto lo elimina de Postman, pero no revoca un token copiado por otra persona.

## 5. Alternativa: peticiones HTTP desde PowerShell

Postman es el consumidor recomendado. Estas llamadas son opcionales y usan el mismo servicio local. Define `$baseUrl = 'http://localhost:8080'`, y usa como `$token` el valor real que copiaste de la respuesta de login:

```powershell
$baseUrl = 'http://localhost:8080'
$login = Invoke-RestMethod -Method Post -Uri "$baseUrl/api/login" -ContentType 'application/json' -Body '{"username":"estudiante","password":"estudiante-demo"}'
$login
$token = $login.accessToken
Invoke-RestMethod -Method Get -Uri "$baseUrl/api/privado" -Headers @{ Authorization = "Bearer $token" }
```

El comando de login guarda la respuesta solo en la variable de la terminal; el paso Postman anterior muestra cómo guardar el token manualmente en el Environment. Para ver también errores HTTP como 401/403, que PowerShell presenta como excepciones, usa la aplicación Postman o captura la respuesta de `Invoke-WebRequest` y consulta su `StatusCode`.
