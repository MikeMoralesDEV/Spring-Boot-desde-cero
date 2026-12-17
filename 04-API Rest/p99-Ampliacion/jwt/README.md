# Ampliación · JWT con una API mínima

Este proyecto independiente muestra **un inicio de sesión, un token y una sola ruta protegida**. Continúa [P3: seguridad con sesión](../../p3-api-seguridad/README.md), pero usa otra forma de recordar la identidad. No hay base de datos, H2, entidades, páginas HTML, cookies, sesión HTTP ni pruebas automatizadas: el consumidor es Postman.

> **Objetivo de la práctica:** seguir la petición desde el JSON de login hasta la firma del token, y después ver cómo Spring comprueba ese token antes de permitir una ruta.

## 1. Antes de empezar

Necesitas JDK 23, una terminal y Postman. Comprueba Java con `java -version`. Abre la carpeta `04-API Rest\p99-Ampliacion\jwt` como proyecto independiente; el `pom.xml` y el wrapper Maven están aquí, no en la raíz del repositorio.

La aplicación necesita una clave externa antes de arrancar. En PowerShell, define una clave de **solo demostración local** y arranca:

```powershell
$env:JWT_SECRET = 'solo-local-no-reutilizar-0123456789-abcdefghij-ABCDEFGHIJ-67890'
.\mvnw.cmd spring-boot:run
```

La cadena de ejemplo es pública, no es un secreto real y no se debe reutilizar. La aplicación comprueba que la clave tenga al menos 32 bytes UTF-8, el mínimo para HS256. Si falta `JWT_SECRET` o es demasiado corta, el arranque falla: **no hay clave por defecto ni secreto oculto en el código**. En un ejercicio propio, crea una clave aleatoria de 32 bytes para esa terminal; no la guardes en Git ni la compartas.

Para compilar sin arrancar el servidor:

```powershell
.\mvnw.cmd package
```

Al terminar de probar, para el servidor con `Ctrl+C` y elimina la variable de la terminal con `Remove-Item Env:JWT_SECRET`. El puerto predeterminado es `8080`; se puede cambiar con `$env:SERVER_PORT = '8081'`. La duración normal es de 300 segundos (cinco minutos). Para probar la caducidad rápidamente, antes de arrancar configura `$env:JWT_TTL_SECONDS = '5'`. Estas variables solo afectan a esa ventana de PowerShell.

La cuenta vive en memoria y se crea al iniciar. Es exclusivamente de demostración:

| Usuario | Contraseña de ejemplo | Rol |
|---|---|---|
| `estudiante` | `estudiante-demo` | `ESTUDIANTE` |

Spring compara la contraseña con un hash **BCrypt**; el valor se codifica al arrancar y no se persiste ni se devuelve al cliente. No hay registro de usuarios ni contraseñas reales.

## 2. Qué ocurre con JWT

JWT significa *JSON Web Token*. Este ejemplo crea un **JWS**: un token con contenido firmado para detectar modificaciones. El token tiene tres partes separadas por puntos:

```text
header.payload.signature
```

- El **header** indica el tipo y el algoritmo; aquí `typ` es `JWT` y `alg` es `HS256`.
- El **payload** contiene claims: `sub` (identidad), `iss` (emisor), `iat` (momento de emisión), `exp` (caducidad) y `roles`.
- La **signature** permite comprobar que el header y el payload no han cambiado y que los firmó alguien con la clave correcta.

Header y payload se codifican como **Base64URL** para transportar JSON en una URL/cabecera. Esa codificación no cifra ni oculta: quien obtenga el token puede leer su contenido. No incluyas contraseñas, datos personales ni información secreta en claims. La firma tampoco cifra.

El servidor firma con **HS256**, un algoritmo HMAC que usa la misma clave secreta para firmar y verificar. El backend solo acepta HS256; comprueba la firma y exige `iss` conocido, `exp` presente y futuro, identidad no vacía y roles con el formato esperado. El filtro **no usa ningún claim hasta que esas comprobaciones terminan**. Alterar el algoritmo, el contenido o la firma no crea un token válido.

El cliente presenta el token explícitamente en la cabecera:

```http
Authorization: Bearer <token>
```

`Bearer` significa que quien posee el token puede usarlo mientras siga vigente; por eso un token robado es una credencial robada. No se guarda en una cookie ni se acepta en la URL o en el cuerpo de otras peticiones. El rol es un permiso (`ESTUDIANTE`); la identidad es el usuario (`estudiante`). En el ejemplo ambos viajan firmados en el payload, pero el servidor decide la autorización después de verificar la firma. El cliente no debe inventar ni editar claims.

## 3. Peticiones que vas a probar

| Método y ruta | Uso | Resultado esperado |
|---|---|---|
| `POST /api/login` | Comprueba usuario y contraseña; devuelve token | `200` o `401` |
| `GET /api/privado` | Lee identidad validada y rol | `200` con token válido; `401` sin token |
| `POST /api/privado` | Método no permitido para esta API | `403` con token válido; `401` sin token |
| Cualquier otra ruta/método | No hay una operación pública accidental | Denegado; `403` si ya estás autenticado |

Los errores de seguridad son JSON: `401` indica que no hay una autenticación válida; `403` que la petición autenticada no tiene permiso, o que la ruta/método no está habilitado. Una contraseña incorrecta en el login también da `401`.

Sigue [Postmans de ejemplo.md](Postmans%20de%20ejemplo.md) para crear el Environment y ejecutar las peticiones copiables, guardar el token **manualmente** en una variable, y comprobar respuestas `200`, `401` y `403`. Incluye también alternativas de verificación por HTTP desde PowerShell.

## 4. Recorrido del código, paso a paso

1. **Dependencias y configuración.** [pom.xml](pom.xml) declara explícitamente Spring Web MVC, Security, validación y Nimbus JOSE + JWT `10.11.1`, una biblioteca mantenida que firma y verifica JWS. Java es 23 y Spring Boot es 4.1.1, como en los proyectos de esta unidad. [application.properties](src/main/resources/application.properties) requiere `JWT_SECRET` sin valor alternativo, fija el emisor y configura la caducidad. [JwtApplication.java](src/main/java/com/example/jwt/JwtApplication.java) arranca la aplicación.
2. **Usuario en memoria y reglas HTTP.** [SecurityConfiguration.java](src/main/java/com/example/jwt/security/SecurityConfiguration.java) configura BCrypt y crea al usuario de demostración. La cadena es **stateless** (no crea sesiones), desactiva formulario, HTTP Basic y logout, solo permite `POST /api/login` y `GET /api/privado` con el rol correcto; el resto se deniega. Devuelve JSON para 401 y 403.
3. **Login y emisión.** [AuthController.java](src/main/java/com/example/jwt/api/AuthController.java) recibe JSON validado y llama a `AuthenticationManager`. Spring comprueba el nombre y la contraseña usando el usuario en memoria y BCrypt. Solo si la autenticación funciona, [JwtService.java](src/main/java/com/example/jwt/security/JwtService.java) construye los claims y Nimbus firma un token HS256. La contraseña no se incluye en el token. [ApiDtos.java](src/main/java/com/example/jwt/api/ApiDtos.java) define los datos de petición y las respuestas JSON.
4. **Petición protegida.** [JwtAuthenticationFilter.java](src/main/java/com/example/jwt/security/JwtAuthenticationFilter.java) busca `Authorization: Bearer ...` antes de que Spring autorice la ruta. Si no hay Bearer, la petición sigue anónima. Si hay token, pide a `JwtService` verificar primero el algoritmo permitido, la firma y los claims obligatorios. Solo entonces convierte identidad y roles validados en la autenticación de Spring.
5. **Respuesta.** [PrivateController.java](src/main/java/com/example/jwt/api/PrivateController.java) se alcanza únicamente después de pasar el filtro y la regla de rol. Lee la identidad y las autoridades ya verificadas y devuelve JSON; no recibe esos valores del cuerpo enviado por Postman.

Si agregas páginas o autenticación que el navegador envía automáticamente, como cookies, no copies sin más la configuración CSRF de este ejemplo. CSRF se desactiva porque **esta aplicación completa** es una API sin cookies de autenticación ni credenciales automáticas del navegador y el Bearer se añade explícitamente en la cabecera. Una API web con cookies necesita protección CSRF; una aplicación con páginas y APIs separadas debería usar cadenas de seguridad separadas, CSRF activo donde corresponda y revisar CORS.

## 5. Comparación con P3: sesión

| Con sesión (P3) | Con este ejemplo JWT |
|---|---|
| Tras validar el login, Spring guarda la autenticación en el servidor. | Tras validar el login, el servidor firma un token y devuelve los claims mínimos. |
| El cliente reenvía `JSESSIONID`, normalmente como cookie automática. | Postman reenvía el token en `Authorization: Bearer ...`. |
| El servidor busca la sesión asociada a la cookie en las peticiones siguientes. | El servidor verifica firma, emisor y caducidad en cada petición; no necesita consultar una sesión. |
| El logout puede invalidar la sesión en el servidor. | Borrar el token del cliente es un logout local; el token robado sigue siendo válido hasta `exp` en este ejemplo. |

JWT puede ser útil cuando varios servicios necesitan verificar una credencial sin compartir una sesión central, pero requiere gestionar claves, caducidad, rotación y revocación con cuidado. **JWT no es automáticamente mejor que sesión**; una sesión opaca suele ser una opción sencilla para una aplicación web tradicional. Para esta API pequeña también podría utilizarse sesión con otro diseño de cliente.

## 6. Seguridad y límites

- **No production-ready.** Este proyecto enseña un flujo mínimo. No incluye usuarios persistentes, autorización configurable, revocación, lista de tokens bloqueados, refresh tokens, rotación automática de claves, almacenamiento seguro de credenciales, despliegue, monitorización ni defensa completa frente a abuso.
- **Sin refresh token:** al caducar, el usuario debe iniciar sesión otra vez. La caducidad corta reduce el tiempo de uso de un token robado, pero no evita el robo.
- **Sin revocación inmediata:** borrar una variable de Postman no invalida el token en el servidor. Reiniciar la aplicación con la misma clave tampoco lo invalida; cambiar la clave deja de aceptar todos los tokens firmados con la anterior.
- **Protege el token:** no lo compartas, no lo pegues en capturas o repositorios y no lo guardes en almacenamiento inseguro. Usa HTTPS en cualquier comunicación fuera del equipo local; TLS protege el token durante el transporte. No registres cabeceras `Authorization`.
- **Protege la clave:** mantenla fuera del código, de Git, de capturas y de servicios externos. La variable de entorno es para ejecutar esta demo local; producción necesita un gestor de secretos y una política de rotación.
- **No envíes credenciales ni tokens a servicios externos.** Usa únicamente `localhost` y el Postman local para esta práctica.

La cabecera Bearer requiere que el cliente tenga el token y lo adjunte; un navegador no la añade automáticamente como una cookie. Eso no elimina todos los riesgos del cliente: protege el almacenamiento, usa HTTPS y evita scripts de terceros no confiables.
