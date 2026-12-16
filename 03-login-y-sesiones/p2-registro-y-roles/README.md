# P2 — Registro y autorización por roles

P2 continúa [P1](../p1-usuarios-persistidos/README.md): conserva Spring MVC,
Thymeleaf, usuarios persistidos y autenticación mediante sesión HTTP. Añade
un formulario de registro y distingue dos roles: **TRABAJADOR** y **ENCARGADO**.
No incluye JWT, API REST ni gestión de roles desde la aplicación.

## Objetivos

- Distinguir autenticación («quién eres») de autorización («qué puedes hacer»).
- Registrar usuarios con `@Valid`, `BindingResult` y contraseñas BCrypt.
- Guardar un rol en la entidad JPA y convertirlo en una autoridad de Spring Security.
- Restringir una ruta con `SecurityFilterChain` y adaptar la navegación con Thymeleaf.
- Comprobar un acceso denegado `403` y la protección CSRF de los formularios.

## Requisitos y arranque

Necesitas Java 23 y MariaDB o MySQL. Crea una **base independiente y vacía**
para este proyecto; no reutilices `p1_login`, porque P2 añade la columna
obligatoria `rol` y no incluye una migración de los usuarios anteriores.

```sql
CREATE DATABASE p2_roles CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

La aplicación utiliza por defecto MariaDB en `localhost:3306`, usuario `root`
y contraseña vacía, igual que P1. Ajusta la conexión si es necesario:

```powershell
$env:DB_URL = "jdbc:mariadb://localhost:3306/p2_roles"
$env:DB_USERNAME = "tu_usuario"
$env:DB_PASSWORD = "tu_password"
.\mvnw.cmd spring-boot:run
```

Para MySQL usa una URL `jdbc:mysql://...` y define
`$env:DB_DIALECT = "org.hibernate.dialect.MySQLDialect"`. Se mantiene el
dialecto comunitario de P1 para MariaDB 10.4; para versiones recientes también
se puede configurar `org.hibernate.dialect.MariaDBDialect`.
`spring.jpa.hibernate.ddl-auto=update` crea o actualiza las tablas de esta
práctica, pero **no sustituye a migraciones** para bases de producción.

Visita `http://localhost:8080`. En el primer arranque se crean estas cuentas:

| Usuario | Contraseña de demostración | Rol |
|---|---|---|
| `trabajador` | `p2-clave-demo` | `TRABAJADOR` |
| `encargado` | `p2-clave-demo` | `ENCARGADO` |

Son credenciales públicas **solo para aprender en local**. `DEMO_PASSWORD`
permite cambiar la contraseña de las cuentas que se creen en adelante. El
inicializador es idempotente: si ya existe un nombre, no cambia su contraseña
ni su rol; modificar la variable no actualiza usuarios existentes.

## Registro

`GET /registro` muestra un formulario independiente de la entidad `Usuario`.
`RegistroFormulario` recibe únicamente nombre de usuario, nombre visible y
contraseña; valida los datos sin permitir elegir el rol. El nombre de usuario
utiliza letras minúsculas, números, puntos, guiones y guiones bajos. La
contraseña debe tener entre 10 y 72 caracteres y no superar 72 bytes UTF-8,
límite relevante para BCrypt.

`RegistroControlador` muestra los errores y comprueba duplicados.
`ServicioUsuarios` codifica la contraseña y asigna **siempre**
`Rol.TRABAJADOR`. Aunque alguien añada un campo `rol=ENCARGADO` a la petición,
no se utiliza. Además de la comprobación previa, la restricción única de la
base de datos resuelve las altas simultáneas con el mismo nombre.

Tras un registro válido se redirige al login; el registro no inicia sesión
automáticamente. Un encargado se incorpora mediante los datos de demostración:
esta práctica no implementa promoción de usuarios.

## De la cuenta a la ruta exclusiva

1. `Usuario` guarda `Rol` como texto mediante `@Enumerated(EnumType.STRING)`.
2. `ServicioUsuarios.loadUserByUsername` obtiene la cuenta y construye
   `UsuarioPrincipal`. Este transforma el rol en la autoridad
   `ROLE_TRABAJADOR` o `ROLE_ENCARGADO`.
3. En `SeguridadConfig`, las rutas `/encargado` y `/encargado/**` requieren
   `hasRole("ENCARGADO")`. Spring Security añade el prefijo `ROLE_` al
   comprobar la autoridad. Una persona anónima va al login; una autenticada
   sin permiso recibe `403`.
4. El fragmento `fragments/navegacion.html` muestra el botón **Zona del
   encargado** solo con `sec:authorize="hasRole('ENCARGADO')"`. Ocultar el
   botón es una ayuda visual; la protección real es la regla del servidor.
5. Después del login el principal y sus autoridades permanecen en la sesión
   HTTP. Si se cambia un rol directamente en BD, una sesión ya iniciada no
   refleja ese cambio automáticamente: hay que cerrar sesión y volver a entrar.

El formulario de registro y el de cierre de sesión usan `POST` y `th:action`;
Thymeleaf incorpora el token CSRF. La vista `error/403.html` informa tanto de
accesos denegados como de peticiones rechazadas por CSRF.

## Comprobaciones

1. Entra como `trabajador`: puedes abrir `/privado`, pero no ves el botón
   de encargado. Escribe `/encargado` en la URL y comprueba el `403`.
2. Cierra sesión y entra como `encargado`: el menú muestra el botón y la ruta
   exclusiva funciona.
3. Registra otra cuenta y entra con ella: es trabajadora y no puede acceder a
   `/encargado`. Comprueba en SQL las columnas `rol` y `contrasena_hash`.
4. Intenta registrar un nombre existente, datos inválidos y un POST sin CSRF.
   Examina en DevTools el campo oculto `_csrf` de los formularios.

Ejecuta `.\mvnw.cmd test` para las pruebas automatizadas. Igual que en P1,
usan la **base MariaDB/MySQL configurada**, no H2: necesitan que exista y que
las cuentas demo tengan la contraseña predeterminada `p2-clave-demo`. Las
cuentas demo pueden crearse durante el arranque; el registro creado por la
prueba se revierte al terminar. Usa una base de prácticas, no datos reales.
