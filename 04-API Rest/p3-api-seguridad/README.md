# P3 · API REST con sesión y seguridad

P3 continúa [P2](../p2-api-relacional/README.md): las especies y los animales siguen en una base de datos, con la misma relación, DTO, filtros y paginación. Ahora Spring Security exige identificarse para leer y tener el rol `ENCARGADO` para escribir. **Postman es el único cliente de la práctica**: no hay páginas, JWT, Swagger ni tests automatizados. Está diseñada para aprender en local, no para publicarla en Internet.

## 1. Conceptos antes de empezar

Una **API** ofrece operaciones mediante HTTP; Postman envía una petición (método, URL, cabeceras y, a veces, cuerpo) y recibe un estado y, normalmente, JSON. Un **recurso** es un elemento al que damos una dirección: por ejemplo `/api/animales/5`. CRUD significa crear, leer, actualizar y borrar.

**Autenticación** responde «¿quién eres?»: aquí se verifica nombre de usuario y contraseña. **Autorización** responde «¿puedes hacer esto?»: un rol es una etiqueta de permisos asignada a una cuenta. `LECTOR` puede leer; `ENCARGADO` puede leer y escribir. Spring Security representa internamente estos roles como `ROLE_LECTOR` y `ROLE_ENCARGADO`; `hasRole("ENCARGADO")` añade el prefijo automáticamente. No se envía el rol desde Postman.

La **sesión HTTP** es información que mantiene el servidor entre peticiones. Tras verificar la contraseña, guarda en ella un contexto con la identidad y sus roles. Una **cookie** es un pequeño dato que el servidor pide al cliente guardar y reenviar: aquí `JSESSIONID` identifica la sesión, no contiene la contraseña ni los datos del usuario. Postman conserva esa cookie para el mismo host y la envía automáticamente; sin ella, la siguiente petición no sabe quién eres. Cualquier persona que robe una cookie de sesión válida podría usarla: no la compartas. La cookie es `HttpOnly` y `SameSite=Lax`; en producción se necesita también HTTPS y cookie `Secure`, configuración apropiada de dominio y despliegue. Esta práctica usa HTTP local para aprender.

Antes del login, al solicitar CSRF ya existe una sesión anónima. Al autenticar, Spring cambia su identificador (**protección frente a fijación de sesión**): Postman debe aceptar la nueva cookie. Al cerrar sesión se invalida la sesión del servidor, se elimina su autenticación y se indica al cliente que borre la cookie. Una cookie antigua ya no permite entrar. La sesión es temporal y vive en memoria del servidor: al reiniciar se pierden las sesiones, aunque las cuentas y recursos sigan en la base.

**401** significa que falta autenticación o las credenciales de login son incorrectas. **403** significa que se ha denegado la petición: puede faltar el rol o fallar CSRF, incluso antes de intentar autenticar. Ambos errores de seguridad y el resultado del login/logout son JSON, sin formularios HTML ni redirecciones. En una petición de escritura sin sesión y sin token puede llegar primero el 403 de CSRF; para distinguirlo de autorización prueba con un token válido.

### ¿Por qué CSRF incluso en una API?

**CSRF** (*Cross-Site Request Forgery*, falsificación de petición entre sitios) es el riesgo de que otro sitio provoque una petición usando una cookie que el cliente adjunta automáticamente. No basta con comprobar la cookie. Para las operaciones que pueden cambiar estado, incluido el login (evita iniciar una sesión no deseada) y el logout, exigimos además un **token CSRF**: valor impredecible asociado a la sesión que el cliente copia en una cabecera. El servidor compara el valor recibido con el esperado. No es una contraseña ni sustituye la autorización. GET no modifica recursos y no requiere esa cabecera.

`GET /api/csrf` devuelve `{"headerName":"X-CSRF-TOKEN","token":"..."}` y crea una sesión si es necesario. Copia el token completo en la cabecera indicada, junto con la cookie **de esa misma sesión**, para cada POST, PUT y DELETE. Spring protege el token en la respuesta con una máscara, por lo que su texto puede variar entre GET sin que necesariamente haya cambiado el valor interno; usa el último recibido. Tras un login correcto Spring invalida el token anterior: pide otro con la nueva cookie. Tras logout pide uno nuevo antes de volver a entrar. No desactivamos CSRF.

## 2. Preparar base y arrancar

Requisitos: JDK 23 o superior, Postman y MariaDB 10.4 de XAMPP o MySQL. Comprueba `java -version` y `JAVA_HOME`. Arranca MariaDB y crea una base **nueva y vacía**, por ejemplo desde phpMyAdmin:

```sql
CREATE DATABASE p3_api_seguridad CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

Si existe, no la reutilices sin comprobarla: escoge otro nombre y establece `DB_URL`. No borres ni modifiques bases ajenas. `ddl-auto=update` crea o modifica tablas en la base elegida; es una comodidad docente, no migraciones de producción. No apuntes a bases importantes. Por defecto: MariaDB en `localhost:3306`, `root`, contraseña vacía **solo para XAMPP local** y `MariaDBLegacyDialect` comunitario compatible con 10.4. No guardes contraseñas reales en el proyecto.

Desde esta carpeta en PowerShell:

```powershell
.\mvnw.cmd package
.\mvnw.cmd spring-boot:run
```

El wrapper descarga Maven la primera vez si es necesario. En macOS/Linux se usa `./mvnw`. Espera al arranque; la URL es `http://localhost:8080`. Detén el proceso con Ctrl+C. Para otra conexión, configura variables en la misma ventana antes de arrancar:

```powershell
$env:DB_URL='jdbc:mariadb://localhost:3306/otra_base_vacia'
$env:DB_USERNAME='tu_usuario'
$env:DB_PASSWORD='tu_contraseña'
.\mvnw.cmd spring-boot:run
```

Para MySQL, crea también una base aislada allí y cambia URL y dialecto:

```powershell
$env:DB_URL='jdbc:mysql://localhost:3306/p3_api_seguridad'
$env:DB_USERNAME='tu_usuario'
$env:DB_PASSWORD='tu_contraseña'
$env:DB_DIALECT='org.hibernate.dialect.MySQLDialect'
.\mvnw.cmd spring-boot:run
```

Quita las variables con `Remove-Item Env:DB_URL`, `Env:DB_USERNAME`, `Env:DB_PASSWORD` y `Env:DB_DIALECT` para recuperar los valores predeterminados en esa ventana. Si falla, revisa JDK, puerto, servidor, base, permisos y dialecto. Se puede usar otro puerto con `.\mvnw.cmd spring-boot:run "-Dspring-boot.run.arguments=--server.port=8081"`, adaptando las URL.

### Cuentas exclusivamente de demostración

| Usuario | Contraseña de ejemplo | Rol | Permisos |
|---|---|---|---|
| `lectora` | `lectora-demo` | `LECTOR` | leer |
| `encargado` | `encargado-demo` | `ENCARGADO` | leer y escribir |

Al arrancar se crean si falta cada nombre, en `usuarios_api`; nunca se sobrescribe una cuenta existente. Se guarda un **hash BCrypt**, no la contraseña original: es una transformación unidireccional que permite comprobar la contraseña sin recuperarla. Estas credenciales son públicas y débiles a propósito; no son contraseñas reales ni deben usarse fuera de esta práctica. No hay registro ni gestión de usuarios. Si alteras las cuentas ya guardadas, reiniciar no las restablece: utiliza una base nueva de prácticas.

## 3. Guía completa y copiable de Postman

En Postman crea un Environment con `baseUrl` = `http://localhost:8080`, y variables `csrf`, `especieId` y `animalId` inicialmente vacías. Selecciónalo arriba a la derecha. Para cada petición crea **New → HTTP**, escoge método y URL, luego **Send**. Mantén activado el almacén automático de cookies; comprueba en **Cookies** las de `localhost`. No escribas la cabecera `Cookie` a mano ni uses la pestaña Authorization. Para los POST/PUT de recursos usa **Body → raw → JSON**; para login usa **Body → x-www-form-urlencoded**. Las variables se usan como `{{baseUrl}}`, etc.

1. Sin cookie, `GET {{baseUrl}}/api/animales` → **401** JSON. Si recibes 200 elimina solo las cookies de esta práctica para `localhost` en Postman y repite.
2. `GET {{baseUrl}}/api/csrf` → **200**, JSON con `headerName` y `token`. Copia el valor completo de `token` a la variable `csrf`. Postman guarda `JSESSIONID`.
3. `POST {{baseUrl}}/api/login`, en **Headers** añade `X-CSRF-TOKEN: {{csrf}}`; en **Body → x-www-form-urlencoded** añade `username=encargado` y `password=encargado-demo` como dos filas → **200**. La cookie de sesión cambia. Con contraseña errónea se obtiene **401**; sin CSRF válido, **403**.
4. Repite `GET {{baseUrl}}/api/csrf` y sustituye `csrf` por el nuevo token; el del paso 2 ya no sirve tras el login.
5. `GET {{baseUrl}}/api/especies` → **200**, página vacía si la base es nueva. `POST {{baseUrl}}/api/especies`, cabecera `X-CSRF-TOKEN: {{csrf}}`, cuerpo JSON `{"nombre":"Perro"}` → **201**. Copia el `id` devuelto a `especieId`; no supongas que es 1.
6. `POST {{baseUrl}}/api/animales`, misma cabecera, cuerpo JSON `{"nombre":"Luna","edad":3,"especieId":{{especieId}}}` → **201**. Copia el `id` a `animalId`. Las variables numéricas no llevan comillas. `GET {{baseUrl}}/api/animales/{{animalId}}` → **200**. `GET {{baseUrl}}/api/animales?nombre=Lu&especieId={{especieId}}&pagina=0&tamano=10&ordenar=edad&direccion=asc` muestra filtros y página.
7. `PUT {{baseUrl}}/api/animales/{{animalId}}`, cabecera CSRF y cuerpo `{"nombre":"Sol","edad":4,"especieId":{{especieId}}}` → **200**. Sin cabecera CSRF la escritura da **403**. Con ella, `DELETE {{baseUrl}}/api/animales/{{animalId}}` → **204**; después `DELETE {{baseUrl}}/api/especies/{{especieId}}` → **204**. Borrar primero una especie con animales da **409**.
8. `POST {{baseUrl}}/api/logout` con `X-CSRF-TOKEN: {{csrf}}`, sin cuerpo → **200**. `GET {{baseUrl}}/api/animales` → **401**.
9. Para comprobar **403 por rol**, solicita otro CSRF, copia el nuevo token, repite el login usando `lectora` y `lectora-demo`, solicita y copia **otro** token tras entrar. GET de animales → **200**; POST de especie con ese token y `{"nombre":"Perro"}` → **403**. Cierra sesión con el token de lectora.

**Dos usuarios:** Postman comparte las cookies por dominio entre pestañas; abrir otra pestaña o cambiar de environment no crea otra sesión. Para evitar mezclar identidades, realiza logout y el ciclo CSRF/login/CSRF entre usuarios. Si empleas dos instalaciones/perfiles con almacenes de cookies independientes, mantén también tokens y variables separados: un token de una sesión no sirve para la otra. Cambiar solo el usuario sin cerrar la sesión no demuestra dos sesiones independientes.

[Postmans de ejemplo.md](Postmans%20de%20ejemplo.md) contiene el mismo flujo con más peticiones concretas, incluidas especies y errores.

## 4. Contrato de recursos heredado de P2

Todos los GET siguientes requieren sesión autenticada; POST, PUT y DELETE requieren además `ENCARGADO` y CSRF válido. Las rutas llevan ids enteros positivos; reemplaza `{id}` por el id real devuelto.

| Método | Ruta | Resultado correcto |
|---|---|---|
| GET | `/api/especies`, `/api/animales` | 200 con página |
| GET | `/api/especies/{id}`, `/api/animales/{id}` | 200 con DTO |
| POST | `/api/especies`, `/api/animales` | 201, DTO y cabecera `Location` |
| PUT | `/api/especies/{id}`, `/api/animales/{id}` | 200, DTO actualizado |
| DELETE | `/api/especies/{id}`, `/api/animales/{id}` | 204 sin cuerpo |

PUT sustituye todos los campos editables. Especie recibe `{"nombre":"Perro"}`; animal recibe `{"nombre":"Luna","edad":3,"especieId":1}` con un id de especie existente. Los nombres admiten hasta 80 caracteres no vacíos y se recortan; edad es entero 0–100. Animal devuelve por ejemplo `{"id":1,"nombre":"Luna","edad":3,"especie":{"id":1,"nombre":"Perro"}}`. Eliminar especie referenciada produce 409. Un id inexistente produce 404; validación, tipo, JSON inválido o campo desconocido producen 400; formato no soportado puede producir 415.

Colecciones aceptan `nombre` como fragmento sin distinguir mayúsculas; animales acepta además `especieId` y combina ambos filtros. `pagina` empieza en 0 (máximo 1000000), `tamano` va de 1 a 100; valores por defecto 0 y 10. `ordenar` acepta `id` o `nombre`, también `edad` para animales; `direccion` es `asc` o `desc`, por defecto `id` ascendente. El id desempata. La página contiene `contenido`, `pagina`, `tamano`, `totalElementos`, `totalPaginas`, `primera`, `ultima`. Consulta [P2](../p2-api-relacional/README.md) para explicaciones adicionales del modelo.

## 5. Recorrido por los archivos

1. [pom.xml](pom.xml) añade Security a Web MVC, JPA, Validation, conectores MariaDB/MySQL y dialecto comunitario. [application.properties](src/main/resources/application.properties) configura base, JSON estricto y cookie.
2. [Aplicacion.java](src/main/java/com/example/apirelacional/Aplicacion.java) arranca Spring. [SeguridadConfig.java](src/main/java/com/example/apirelacional/configuracion/SeguridadConfig.java) define BCrypt, búsqueda de cuentas, cuentas demo y cadena de filtros: CSRF, autenticación, permisos, respuestas JSON, fijación y logout. Los filtros se ejecutan **antes** de los controladores.
3. [Usuario.java](src/main/java/com/example/apirelacional/modelo/Usuario.java) y [UsuarioRepositorio.java](src/main/java/com/example/apirelacional/repositorio/UsuarioRepositorio.java) guardan y buscan cuentas; `UserDetailsService` adapta la entidad al usuario de Spring, sin devolverla como JSON. El hash se usa al comprobar la contraseña; Spring borra credenciales del principal autenticado.
4. [CsrfControlador.java](src/main/java/com/example/apirelacional/controlador/CsrfControlador.java) entrega nombre de cabecera y token para Postman. El login lo procesa un filtro, no este controlador: recibe formulario `username` y `password`, no JSON. Logout también lo procesa un filtro.
5. [EspecieControlador.java](src/main/java/com/example/apirelacional/controlador/EspecieControlador.java) y [AnimalControlador.java](src/main/java/com/example/apirelacional/controlador/AnimalControlador.java) reciben rutas, parámetros y cuerpos solo después de pasar seguridad. [Dtos.java](src/main/java/com/example/apirelacional/dto/Dtos.java) define entradas/salidas; [Parametros.java](src/main/java/com/example/apirelacional/controlador/Parametros.java) valida id y paginación; [ErrorApi.java](src/main/java/com/example/apirelacional/excepcion/ErrorApi.java) traduce errores de negocio/validación a JSON.
6. [Servicio.java](src/main/java/com/example/apirelacional/servicio/Servicio.java) valida relaciones, transforma DTO y entidades dentro de transacciones. [Animal.java](src/main/java/com/example/apirelacional/modelo/Animal.java), [Especie.java](src/main/java/com/example/apirelacional/modelo/Especie.java) y sus [repositorios](src/main/java/com/example/apirelacional/repositorio/) persisten la relación muchos a uno.

El código se organiza en paquetes por responsabilidad: `controlador`, `servicio`, `repositorio`, `modelo`, `dto`, `excepcion` y `configuracion`. La clase principal permanece en el paquete raíz para que Spring descubra los componentes de sus subpaquetes.

### DTO y seguridad

Un **DTO** es un objeto de transporte: el de entrada enumera campos que se aceptan; el de salida selecciona los que se muestran. Las entidades representan tablas y no se devuelven directamente. Por eso un campo nuevo de entidad no se publica o modifica automáticamente y no se exponen relaciones/proxies JPA. Jackson rechaza campos desconocidos. Pero un DTO **no** comprueba quién solicita ni si tiene permiso: para eso están autenticación y autorización. Tampoco basta con ocultar el hash; no existe ningún endpoint para consultar usuarios.

### Diferencias con P2 y login Thymeleaf

P2 no pedía identidad y cualquiera podía escribir. P3 mantiene el contrato de datos y añade cuentas, filtros y sesión. En [login persistido](../../03-login-y-sesiones/p1-usuarios-persistidos/README.md) el navegador recibe HTML de Thymeleaf, envía un formulario y es redirigido a páginas; aquí Postman recibe JSON, envía el formulario de login manualmente y nunca se redirige al login. Ambos usan sesión y CSRF, pero aquí el token se obtiene explícitamente por JSON. No se envían credenciales en cada petición y no se usa JWT.

## 6. Límites y solución de problemas

Si llega 403, comprueba primero token **actual** y cookie, y después el rol. Si llega 401 tras login, revisa que Postman aceptó la nueva cookie, que la URL usa siempre el mismo host/puerto y que el servidor no se reinició. `localhost` y `127.0.0.1` tienen almacenes distintos. Un token no se comparte entre sesiones; logout, nuevo login o caducidad requieren repetir el flujo. No pongas espacios ni comillas al copiarlo. No uses GET para cerrar sesión. La configuración es para un servidor local de aprendizaje: para producción faltan HTTPS, gestión segura de credenciales, despliegue y protección adicionales, caducidad y administración de sesiones, migraciones y revisión de seguridad.
