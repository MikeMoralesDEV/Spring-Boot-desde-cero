# P1 — Usuarios persistidos con Spring Security

P1 continúa [P0: Login básico](../p0-login-basico/README.md). El formulario, el login y la sesión HTTP siguen funcionando como antes; el cambio principal es que Spring Security ahora busca al usuario en MariaDB/MySQL en vez de encontrarlo en memoria. Después de iniciar sesión, la zona privada saluda a la persona por el nombre visible guardado en su cuenta.

## Objetivos

- Reconocer qué responsabilidad conserva Spring Security y qué cambia al usar una base de datos.
- Seguir el recorrido `filtro de login → UserDetailsService → repositorio → usuario persistido`.
- Entender por qué guardamos un hash BCrypt y no la contraseña original.
- Conocer por qué esta práctica mantiene BCrypt y qué alternativas existen.
- Diferenciar el nombre usado para iniciar sesión del nombre que se muestra en la web.
- Ver cómo el principal autenticado puede aportar información a un controlador y a una plantilla Thymeleaf.
- Comprobar que la autenticación sigue manteniéndose con una sesión HTTP.

## Requisitos

- Java 23.
- MariaDB Server o MySQL Server iniciado.
- Una base de datos vacía llamada `p1_login`.

Créala una vez antes de arrancar la aplicación. La crea la persona que prepara el entorno, no el inicializador Java:

```sql
CREATE DATABASE p1_login
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;
```

**¿Qué crea cada parte?** El comando SQL de arriba crea la base de datos `p1_login`. `UsuarioDemoInicializador.java` no crea bases ni tablas: solo inserta las cuentas de prueba dentro de una base ya disponible. Al arrancar, Hibernate crea o actualiza la tabla `usuarios` porque `spring.jpa.hibernate.ddl-auto=update`.

La aplicación usa MariaDB en `localhost:3306`, el usuario `root` y contraseña vacía si no se configuran otras credenciales. Ajusta la conexión a tu instalación con variables de entorno en PowerShell:

```powershell
$env:DB_URL = "jdbc:mariadb://localhost:3306/p1_login"
$env:DB_USERNAME = "tu_usuario"
$env:DB_PASSWORD = "tu_password"
```

La URL puede usar `jdbc:mysql://` si trabajas con MySQL; el proyecto incluye ambos drivers. En ese caso, configura también el dialecto de Hibernate para MySQL:

```powershell
$env:DB_DIALECT = "org.hibernate.dialect.MySQLDialect"
```

El MariaDB disponible para esta práctica es la versión 10.4. Hibernate actual recomienda MariaDB 10.6 o posterior; por eso el proyecto usa el dialecto comunitario de compatibilidad para MariaDB antigua. Si tienes una versión más reciente, puedes dejar que Hibernate la detecte usando `org.hibernate.dialect.MariaDBDialect` en `DB_DIALECT`. No guardes contraseñas reales en `application.properties` ni en Git.

## Ejecutar

Desde esta carpeta:

```powershell
.\mvnw.cmd spring-boot:run
```

Abre [http://localhost:8080](http://localhost:8080). Al arrancar, Hibernate crea o actualiza la tabla `usuarios` y `UsuarioDemoInicializador` añade las siguientes cuentas si aún no existen:

| Nombre de usuario | Contraseña de demostración | Nombre visible |
|---|---|---|
| `alumno` | `p1-clave-demo` | Ana López |
| `alumno2` | `p1-clave-demo` | Carlos Ruiz |
| `docente` | `p1-clave-demo` | Marta García |

Todas las cuentas de demostración comparten la contraseña para que sea fácil comparar cómo el mismo login recupera distintos usuarios y saludos. En la tabla se almacena un hash BCrypt distinto para cada cuenta, no esa contraseña en texto plano.

Si quieres cambiar la contraseña compartida de las cuentas que se creen en adelante, define `DEMO_PASSWORD` antes de iniciar la aplicación:

```powershell
$env:DEMO_PASSWORD = "otra-clave-solo-para-pruebas"
```

El inicializador comprueba cada nombre por separado. Solo crea las cuentas que falten y no cambia la contraseña ni el nombre visible de cuentas que ya existen. Por eso, cambiar `DEMO_PASSWORD` no cambia la contraseña de las cuentas ya guardadas. Si una cuenta ya existe y no recuerdas su contraseña, vuelve a crear la base de datos de prácticas o actualiza esa cuenta de forma controlada desde la base.

## El recorrido del login

1. El navegador envía `POST /login` con los campos `username` y `password`.
2. Un filtro de Spring Security intercepta la petición antes de que llegue a un controlador MVC. `loginPage("/login")` indica qué plantilla muestra el formulario; el filtro procesa el envío.
3. Spring Security llama a `ServicioUsuarios.loadUserByUsername(...)`. El servicio busca el nombre de usuario mediante `UsuarioRepositorio`.
4. El servicio convierte la entidad `Usuario` en un `UsuarioPrincipal`, el objeto que Spring Security utiliza para representar a quien se ha autenticado.
5. Spring Security compara la contraseña recibida con `contrasenaHash` usando `PasswordEncoder`. BCrypt permite verificar la contraseña sin recuperarla del hash.
6. Si coincide, Spring Security borra las credenciales del resultado de autenticación. Como `UsuarioPrincipal` implementa `CredentialsContainer`, su método `eraseCredentials()` pone el hash a `null` antes de guardar el contexto en la sesión HTTP. El hash original sigue en la base de datos.
7. Spring Security guarda el contexto de autenticación en la sesión HTTP. Si el usuario intentaba abrir una página protegida, vuelve a esa página; si abrió `/login` directamente, `defaultSuccessUrl("/privado")` le lleva a la zona privada. En las siguientes peticiones, el navegador envía la cookie de sesión: no tiene que volver a enviar la contraseña.
8. Al pedir `/privado`, Spring Security proporciona el principal autenticado al parámetro `@AuthenticationPrincipal` del controlador. El controlador añade su nombre visible al `Model`, y Thymeleaf lo presenta en la página.
9. El formulario de cierre envía `POST /logout`. El filtro correspondiente invalida la autenticación y redirige al formulario de login.

Los métodos anotados con `@Bean` se ejecutan al configurar Spring. El formulario no los llama directamente: los filtros de seguridad usan los componentes que la aplicación ha configurado.

## Piezas nuevas

- `modelo/Usuario.java`: entidad JPA. Distingue `nombreUsuario` (credencial de acceso), `nombreVisible` (saludo) y `contrasenaHash` (hash guardado, no la contraseña original).
- `repositorio/UsuarioRepositorio.java`: interfaz Spring Data JPA. El nombre `findByNombreUsuario` permite a Spring Data generar la consulta.
- `servicio/ServicioUsuarios.java`: implementa el contrato `UserDetailsService` que Spring Security usa para encontrar una cuenta.
- `seguridad/UsuarioPrincipal.java`: adapta la entidad al contrato `UserDetails` y conserva el dato adicional `nombreVisible`.
- `config/UsuarioDemoInicializador.java`: crea de forma idempotente tres cuentas de prueba y codifica la contraseña antes de guardarla.
- `controlador/PaginasControlador.java`: recibe el principal autenticado, coloca el nombre visible en el modelo MVC y devuelve la plantilla.
- `templates/privado.html`: muestra el nombre con `th:text`, que escapa el contenido como texto HTML.

## Por qué no guardamos la entidad JPA en la sesión

La sesión HTTP mantiene información entre peticiones; no debería convertirse en un almacén de entidades JPA. Una entidad como `Usuario` pertenece al trabajo de persistencia: Hibernate la gestiona mientras consulta y actualiza la base de datos. Al terminar esa operación, la entidad puede quedar separada de Hibernate, y sus relaciones diferidas podrían fallar si alguien intenta leerlas más tarde. Además, guardar entidades en la sesión acopla la sesión web a la base de datos y puede conservar más datos de los que hacen falta.

Por eso `UsuarioPrincipal` es un objeto pequeño que copia los datos necesarios para Spring Security y para la vista, incluido el nombre visible. Implementa `Serializable` para que el principal pueda formar parte de la sesión HTTP. El controlador recibe ese principal mediante `@AuthenticationPrincipal`; no vuelve a buscar la entidad ni necesita conocer Hibernate.

El principal necesita el hash mientras Spring Security comprueba la contraseña durante el login, pero no después. Implementa `CredentialsContainer` para que el gestor de autenticación pueda llamar a `eraseCredentials()` tras validar correctamente la contraseña. Así el principal guardado en la sesión conserva el nombre de usuario y el nombre visible, pero ya no el hash. Esto no borra el hash almacenado en la base de datos.

## Lo que P1 todavía no hace

- No hay registro de cuentas ni edición de perfiles.
- No se asignan permisos para decidir qué acciones puede realizar cada persona; la autoridad `USUARIO` se mantiene por continuidad con P0 y no protege rutas por roles.
- No se implementan API REST ni JWT. Esta práctica conserva formularios web y sesión HTTP.
- La contraseña de demostración está pensada exclusivamente para aprender en local. No uses esta cuenta ni el valor predeterminado en un entorno real.
- `spring.jpa.hibernate.ddl-auto=update` crea o ajusta la tabla para facilitar el ejercicio; no es una estrategia de migración para producción.

## Pruebas

Ejecuta:

```powershell
.\mvnw.cmd test
```

### ¿Por qué mantenemos BCrypt?

BCrypt es un algoritmo maduro y muy extendido para almacenar contraseñas. Spring Security lo proporciona directamente y P1 continúa el mismo ejemplo de P0: así aprendemos a recuperar usuarios desde MariaDB/MySQL sin introducir a la vez otro algoritmo ni parámetros nuevos.

Para sistemas nuevos, **Argon2id suele ser la recomendación actual**, porque su uso de memoria hace más costosos ciertos ataques con hardware especializado. Scrypt también utiliza memoria; PBKDF2 puede encajar cuando se necesita cumplir determinados estándares. En la práctica profesional la elección depende del riesgo, la plataforma y los requisitos de la organización: no todos los equipos usan el mismo encoder. Argon2id necesita calibrar el coste de memoria y tiempo para el entorno real y puede requerir una dependencia adicional de Spring Security. BCrypt sigue siendo una opción válida y ampliamente desplegada, pero para un producto nuevo conviene comparar las recomendaciones de seguridad vigentes y ajustar el encoder al entorno, no copiar sin más los valores de una práctica.

## `serialVersionUID` en `UsuarioPrincipal`

`UserDetails` hereda el contrato Java `Serializable`, así que el principal también puede guardarse como datos y reconstruirse después. `serialVersionUID` es como el número de versión del formato de esos datos: al reconstruir el objeto, Java compara el número guardado con el de la clase actual. Aquí vale `1L` porque es la primera versión. No es el ID del usuario ni de la sesión. En esta aplicación no lo usamos para buscar cuentas; sirve para que Java detecte si intenta leer datos guardados con una versión incompatible de la clase. Tampoco significa que el navegador reciba el principal.

Las pruebas usan la base MariaDB/MySQL configurada en `application.properties`; **no se usa H2**. Antes de ejecutarlas, arranca el servidor y crea `p1_login` como indican los requisitos. Las pruebas pueden dejar o completar las cuentas de demostración en esa base, pero no borran ni recrean las tablas. Comprueban que hay tres cuentas persistidas con hashes BCrypt, que tras el login el principal de la sesión ya no conserva el hash, que el saludo usa el nombre visible, que una contraseña errónea no autentica y que el cierre de sesión vuelve a proteger la página privada.
