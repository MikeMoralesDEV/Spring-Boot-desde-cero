# P3 — Login, registro, roles y preferencia de usuario

## Enunciado

Desarrolla una aplicación web con **Spring Boot, Spring MVC, Thymeleaf, Spring
Security y MariaDB o MySQL** para el contexto de tu proyecto intermodular. Puede
ser una aplicación independiente o un módulo de tu proyecto. El objetivo es
que sus usuarios puedan registrarse e iniciar sesión, y que las páginas
privadas estén protegidas según sus roles.

Usa **formularios Thymeleaf y sesión HTTP**, como en P0–P2. No se pide una API
REST ni JWT. Antes de empezar la parte de cookies, sigue el
[ejemplo guiado de cookies](../p3-cookies/README.md).

## Requisitos

### 1. Usuarios, registro y login

1. El **index público** presenta el proyecto y muestra un saludo: uno general
   para visitantes y uno personalizado cuando haya una persona autenticada.
   Incluye navegación a login y registro.
2. Crea una **vista de login** y una **vista de registro** con Thymeleaf. El
   login comprueba la cuenta persistida y mantiene la autenticación en sesión.
   Permite cerrar sesión mediante `POST`.
3. Guarda los usuarios en MariaDB/MySQL y protege sus contraseñas con
   `PasswordEncoder` y BCrypt. No almacenes contraseñas en texto plano ni subas
   credenciales reales a Git.
4. Valida el registro en el servidor: datos obligatorios, contraseña y nombre
   de usuario duplicado. Muestra los errores en el formulario. Ante un registro
   correcto, permite iniciar sesión con la cuenta creada.

### 2. Roles y autorización

5. Identifica los roles de tu proyecto. Usa **al menos tres roles diferentes**;
   si tu proyecto necesita dos o menos, inventa los necesarios para esta
   práctica. Explica qué puede hacer cada uno.
6. Prepara **al menos una vista privada exclusiva para cada rol**. Las rutas
   deben estar restringidas en `SecurityFilterChain`; una persona autenticada
   con un rol que no corresponda debe recibir `403`. Una persona anónima debe
   ser dirigida al login para acceder a las páginas protegidas.
7. Adapta la navegación de Thymeleaf a los permisos. **Ocultar enlaces no
   sustituye a proteger las rutas en el servidor**: comprueba también el acceso
   escribiendo la URL directamente.
8. El formulario público **no puede asignar roles privilegiados** aunque alguien
   manipule la petición. Asigna en el servidor un rol público apropiado y
   explica cómo se crean o asignan los demás roles de forma controlada. Puedes
   utilizar cuentas iniciales de demostración con contraseñas solo de prácticas;
   prepara al menos una cuenta de cada rol para la corrección. No se exige una
   pantalla de administración de usuarios o roles.

### 3. Preferencia guardada en el cliente

9. Implementa una **cookie HTTP propia**, distinta de `JSESSIONID`, que guarde
   una preferencia no sensible de tu proyecto, por ejemplo el tema o la
   separación de tarjetas. La aplicación debe **escribirla y leerla**:
   selecciona la preferencia, observa un cambio en la página, recarga y
   comprueba que se conserva mientras la cookie sea válida.
10. Define un valor por defecto cuando no exista la cookie y trata los valores
    no admitidos sin confiar en el navegador. Explica dónde se configura su
    duración y qué atributos utilizas. No guardes contraseñas ni datos
    sensibles en ella.

### 4. Explicación y comprobación

11. En el README compara **sesión HTTP, cookie propia y parámetros URL**:
    dónde se conserva la información, para qué usarías cada mecanismo y una
    ventaja o limitación. Distingue la cookie propia de la cookie que identifica
    la sesión. Explica también el mecanismo de autenticación implementado:
    cómo se comprueban las credenciales, qué papel desempeña BCrypt y cómo se
    mantiene la identidad autenticada en la sesión HTTP.
12. Documenta y depura los flujos con IDE, DevTools y consola SQL. Comprueba
    login correcto e incorrecto, registro válido e inválido y duplicado, logout,
    acceso permitido y denegado para cada rol, intento de asignarse un rol
    privilegiado, CSRF, y escritura y lectura de la cookie propia.

## Entrega

- Proyecto completo, con su `pom.xml`, wrapper Maven, código, vistas y estilos.
- `README.md` con requisitos y pasos de arranque, creación de la base,
  configuración mediante variables de entorno, tabla de roles y rutas, cuentas
  de demostración, comparaciones del apartado 4 y comprobaciones realizadas.
  Indica también cómo acceder a la aplicación desde una base nueva.
- Comentarios en el código que expliquen las decisiones relevantes y
  *checklists* breves de lo comprobado mediante depuración. No incluyas claves
  reales.

No se exigen pruebas automatizadas: la comprobación se realiza ejecutando,
documentando y depurando la aplicación, como en las prácticas anteriores.

## Evaluación criterial — RA4

Cada criterio se califica **de forma independiente de 0 a 10**, según las
evidencias de la tabla. Estas deben corresponder a lo implementado y
comprobado en la entrega.

| Criterio | Evidencias de esta práctica |
|---|---|
| **a)** Se han identificado los mecanismos disponibles para el mantenimiento de la información que concierne a un cliente web concreto y se han señalado sus ventajas. | Comparación en el README de sesión, cookie propia y parámetros URL, con ubicación, uso y ventaja o limitación; relación con la aplicación entregada. |
| **b)** Se han utilizado mecanismos para mantener el estado de las aplicaciones web. | Login conservado entre peticiones mediante sesión HTTP, acceso posterior a páginas privadas y pérdida del acceso tras cerrar sesión; comprobación documentada. |
| **c)** Se han utilizado mecanismos para almacenar información en el cliente web y para recuperar su contenido. | Código y demostración de escritura y lectura de una cookie propia de preferencia, cambio visible y persistencia al recargar; DevTools y valor por defecto. |
| **d)** Se han identificado y caracterizado los mecanismos disponibles para la autentificación de usuarios. | Explicación del login con formulario: comprobación de credenciales mediante Spring Security y BCrypt, y mantenimiento de la autenticación en la sesión HTTP. |
| **e)** Se han escrito aplicaciones que integren mecanismos de autentificación de usuarios. | Registro y login funcionales con usuarios persistidos y contraseñas protegidas; al menos tres roles, rutas y vistas protegidas, acceso denegado, logout y CSRF. |
| **f)** Se han utilizado herramientas y entornos para facilitar la programación, prueba y depuración del código. | README y *checklists* con comprobaciones reales; uso del IDE y depurador, consola SQL y DevTools para inspeccionar formulario, sesión, cookie, roles y respuestas HTTP. |

La prueba en papel sobre `SecurityFilterChain` se realizará aparte: permite
aportar evidencia conceptual sobre la configuración y el flujo de
autenticación para **d)**, pero no sustituye la demostración práctica de los
criterios **b), c), e) y f)**.
