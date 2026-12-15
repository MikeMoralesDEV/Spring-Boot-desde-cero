# P0 — Login básico con Spring Security

Primera práctica de la fase 3. Añade autenticación a una aplicación web mínima con Spring MVC y Thymeleaf: una página pública, una página protegida y un formulario de login. Spring Security valida un usuario en memoria y mantiene la autenticación en una sesión HTTP.

## Objetivos

- Reconocer autenticación y autorización como conceptos distintos.
- Seguir el flujo de una petición a una página protegida sin autenticación.
- Configurar una cadena de filtros, un formulario de login y el cierre de sesión.
- Entender el papel de `UserDetailsService` y `PasswordEncoder`.
- Comprobar que la contraseña se almacena como hash BCrypt y no como texto plano.
- Observar que Spring Security conserva la autenticación mediante la sesión HTTP.

## Requisitos y ejecución

- Java 23

Desde esta carpeta:

```powershell
.\mvnw.cmd spring-boot:run
```

Abre [http://localhost:8080](http://localhost:8080). La página inicial es pública; al visitar `/privado`, Spring Security redirige al formulario de `/login`.

Credenciales del ejemplo:

| Usuario | Contraseña |
|---|---|
| `alumno` | `p0-clave-demo` |

Ejecuta las pruebas con:

```powershell
.\mvnw.cmd test
```

## Recorrido

1. `SeguridadConfig` crea un `PasswordEncoder` BCrypt y un `UserDetailsService` en memoria.
2. `SecurityFilterChain` deja públicas `/` y `/login`; el resto de rutas requieren autenticación.
3. La petición anónima a `/privado` se intercepta antes de llegar al controlador y termina en `/login`.
4. El navegador envía un `POST /login` con los campos `username` y `password`. No hay un método de controlador para ese POST: la cadena de filtros de Spring Security lo intercepta antes de que llegue a Spring MVC. `loginPage("/login")` indica qué página mostrar; el filtro de login procesa el POST `/login` y espera esos nombres de campo por defecto.
5. El filtro entrega las credenciales al sistema de autenticación de Spring Security. Este obtiene el usuario del `UserDetailsService` y comprueba la contraseña con `PasswordEncoder.matches`, comparándola con el hash BCrypt. El método `userDetailsService` configura ese servicio; no es el formulario quien lo invoca.
6. Si las credenciales son válidas, Spring Security guarda el contexto de seguridad en la sesión HTTP y redirige al usuario. En la siguiente petición, el navegador envía la cookie de sesión y Spring Security reconoce al usuario sin volver a pedir la contraseña.
7. El formulario de cierre envía un `POST` a `/logout`; con la protección CSRF activa, Thymeleaf incluye el token necesario. Un filtro de Spring Security procesa ese POST, invalida la autenticación y redirige a `/login?logout`.

En resumen: el navegador envía una petición HTTP; esta pasa primero por los filtros de Spring Security y, solo si corresponde, llega a un controlador. Los métodos anotados con `@Bean` se ejecutan al configurar la aplicación y proporcionan los componentes que esos filtros usan; el formulario no llama directamente a esos métodos.

## Límites deliberados

- El usuario y su contraseña de ejemplo están definidos en memoria; al reiniciar, no existe almacenamiento de usuarios.
- La contraseña de demostración está escrita en la configuración para que la práctica se pueda ejecutar inmediatamente. No uses credenciales reales ni copies este patrón para una aplicación desplegada.
- No hay base de datos, registro de usuarios, roles ni recuperación de contraseñas. El usuario incluye una autoridad genérica porque `UserDetails` necesita una; ninguna ruta se restringe por esa autoridad.
- La aplicación usa una sesión HTTP y la cookie de sesión del servidor; **no implementa JWT**.

BCrypt y JWT resuelven problemas diferentes. BCrypt permite almacenar y verificar contraseñas; JWT es un formato de token que puede utilizarse como parte de otro mecanismo de autenticación. Lo aprendido sobre autenticación, `PasswordEncoder` y el flujo de Spring Security será útil más adelante, pero la autenticación por sesión de P0 no se convierte automáticamente en autenticación JWT.

### ¿Por qué usamos BCrypt?

No existe un único algoritmo usado por todas las organizaciones. BCrypt es una opción madura y muy extendida para proteger contraseñas; Spring Security lo incluye directamente y aquí nos permite practicar sin añadir configuración ni dependencias. Por eso lo usamos en P0 y lo mantenemos en P1 para que el cambio importante sea dónde se buscan los usuarios, no cómo se codifican sus contraseñas.

Para sistemas nuevos, **Argon2id suele ser la recomendación actual**: además de ser lento, requiere memoria, lo que dificulta ciertos ataques con hardware especializado. Scrypt también está diseñado para usar memoria; PBKDF2 puede ser adecuado cuando se necesita una implementación aprobada por determinados estándares. La elección profesional depende de los requisitos, la plataforma y la política de seguridad; no hay un algoritmo universal para todos los proyectos. Cambiar a Argon2id también exige elegir y probar sus parámetros de tiempo y memoria, y en Spring puede requerir una dependencia adicional. En estas prácticas priorizamos una base conocida y sencilla; en un sistema real se debe seguir la guía de seguridad vigente y configurar un encoder apropiado para ese entorno.

## Para comprobar y experimentar

1. Visita `/privado` en una ventana privada o después de cerrar sesión. ¿Qué componente responde antes que el controlador?
2. Prueba una contraseña incorrecta y observa el mensaje y la URL.
3. Inicia sesión y vuelve a `/privado`: ¿por qué no hay que enviar la contraseña en cada petición?
4. Cierra sesión e intenta entrar de nuevo.
5. Localiza en el formulario de login el campo CSRF que Thymeleaf genera y explica por qué el cierre de sesión usa `POST`.
