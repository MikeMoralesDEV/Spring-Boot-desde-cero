# Proyecto integrador: migración a API REST

## Objetivo y punto de partida

Integra y adapta tus proyectos anteriores de **persistencia de la fase 02** y de **login y sesiones de la fase 03** para construir una API REST. Puedes utilizar el dominio de tu futuro proyecto intermodular. Esta entrega es independiente de [U6P1](U6P1/enunciado.md).

Si tus proyectos anteriores están separados, integra el modelo de datos y la gestión de usuarios en una sola aplicación ejecutable. Si ya están unidos, parte de esa aplicación. Identifica qué funcionalidades conservas, cuáles adaptas y cuáles dejan de tener sentido sin Thymeleaf.

Como en U6P1, la API sustituye la presentación HTML por operaciones HTTP y respuestas JSON. **Postman será el cliente**: no necesitas crear otra interfaz ni desplegar la aplicación en Internet.

## Requisitos

### Persistencia y funcionalidades

- Conserva las entidades, relaciones y reglas de negocio aplicables de tu proyecto de persistencia. El modelo tendrá al menos **tres entidades de dominio** y **dos tipos de relación**.
- Ofrece un CRUD completo del recurso principal y las operaciones necesarias para crear, consultar o asignar los recursos relacionados. Impide acciones que incumplan la integridad de los datos.
- Adapta las búsquedas, filtros, ordenación y paginación que ya aportaba tu proyecto. Incluye al menos una colección filtrable y paginada.
- Mantén la persistencia en MariaDB o MySQL e incluye los pasos para preparar una base de prácticas aislada. Conserva los datos al reiniciar.

### API y seguridad

- Organiza el código por responsabilidades: modelo, repositorio, servicio, controlador, DTO, configuración y gestión de errores.
- Define **DTO de entrada y salida** para limitar qué datos puede enviar y consultar el cliente; no devuelvas directamente las entidades JPA.
- Usa métodos y códigos HTTP coherentes: `200`, `201` con `Location`, `204`, `400`, `404` y `409` cuando corresponda. Documenta también los errores de seguridad.
- Integra los usuarios persistidos y **al menos tres roles** de la práctica de login. Conserva el registro cuando forme parte de tu proyecto, sin permitir que el usuario se asigne privilegios.
- Protege las operaciones según los roles. Utiliza Spring Security con sesión HTTP y cookie, como en P3 de API; mantén **CSRF activo** y documenta los pasos para obtener y enviar el token. Distingue `401` de `403`.
- Usa contraseñas de demostración únicamente para la práctica y almacena sus hashes, no contraseñas en texto plano. No publiques credenciales reales, cookies ni tokens.

No se exige JWT. Los DTO limitan los datos del contrato, pero no sustituyen a la autenticación ni a la autorización.

## Documentación y verificación

Aplica la guía de [P4](../p4-documentacion/README.md):

1. Describe el encargo y las reglas de negocio que cubre tu API. Incluye una tabla de operaciones, permisos y datos que entran y salen.
2. Documenta el contrato con **OpenAPI** e incluye instrucciones para consultarlo con una herramienta visual como Swagger UI o Swagger Editor. El archivo puede escribirse manualmente o generarse con una integración compatible. Incluye parámetros, DTO, ejemplos y respuestas correctas y de error; refleja también sesión y CSRF. Si usas un servicio externo, no subas información privada.
3. Escribe un `README.md` que permita preparar la base, configurar y arrancar la aplicación, consultar la documentación y reproducir las peticiones. Indica los límites del entorno local.
4. Prepara una **colección de Postman exportada** con las peticiones necesarias para verificar login, logout, permisos, CRUD, relaciones, filtros, paginación y errores. Usa variables para la URL, los identificadores y el token CSRF. No incluyas cookies, tokens ni credenciales reales.

Comprueba también la persistencia tras reiniciar. En la demostración tendrás que consumir tu API con Postman; **no se requieren capturas de Postman**.

## Entrega

- Proyecto Maven ejecutable, con su wrapper, código y configuración.
- Script SQL o instrucciones para preparar la base de datos, sin modificar datos ajenos.
- `README.md`, contrato OpenAPI e instrucciones para consultarlo visualmente.
- Colección de Postman exportada, con ejemplos y variables necesarios para reproducir las comprobaciones.

En la demostración muestra la documentación y consume el servicio: autentícate, utiliza dos roles con permisos distintos, realiza operaciones de negocio, comprueba respuestas de éxito y error y demuestra la persistencia. No entregues capturas de Postman como evidencia obligatoria.

## Rúbrica RA7

| Criterio | Evidencia |
|---|---|
| **a)** Se han reconocido las características propias y el ámbito de aplicación de los servicios web. | Descripción en la documentación del ámbito y las características del servicio desarrollado. |
| **b)** Se han reconocido las ventajas de utilizar servicios web para proporcionar acceso a funcionalidades incorporadas a la lógica de negocio de una aplicación. | Lógica de negocio reutilizable mediante la API, accesible desde Postman y separada de la presentación. |
| **c)** Se han identificado las tecnologías y los protocolos implicados en el consumo de servicios web. | Uso de Postman, HTTP, JSON y sesión en las peticiones y respuestas del servicio. |
| **d)** Se han utilizado los estándares y arquitecturas más difundidos e implicados en el desarrollo de servicios web. | API basada en recursos HTTP, JSON y contrato OpenAPI. |
| **e)** Se ha programado un servicio web. | Proyecto funcional con persistencia, relaciones, operaciones, DTO y seguridad. |
| **f)** Se ha verificado el funcionamiento del servicio web. | Colección de Postman y demostración de operaciones, persistencia, permisos y errores. |
| **g)** Se ha consumido el servicio web. | Peticiones y respuestas realizadas con Postman durante la demostración. |
| **h)** Se ha documentado un servicio web. | README, contrato OpenAPI y descripción de instalación, rutas, modelos y permisos, con instrucciones para visualizarlo. |
