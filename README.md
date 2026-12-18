# Spring Boot desde cero

Este repositorio reúne materiales y proyectos independientes para aprender desarrollo web con Java y Spring Boot. Lo organizo por fases para avanzar desde páginas generadas en el servidor hasta persistencia, autenticación, servicios REST, producción e integración de información externa.

Cada miniaplicación es un proyecto Maven autónomo: tiene su propio `pom.xml`, wrapper, código, recursos y, cuando corresponde, pruebas. **No hay un proyecto Maven agregador ni es necesario ejecutar el monorepo completo para trabajar en una práctica**: organizo cada miniapp para poder distribuirla y ejecutarla por separado, sin dependencias entre proyectos. Así el alumnado puede centrarse en la aplicación que le corresponde y no necesita arrancar las demás.

## Recorrido por el repositorio

| Fase | Contenido | Material disponible |
|---|---|---|
| [`01-no-persistencia-ssr`](01-no-persistencia-ssr/README.md) | Aplicaciones web sin persistencia, Spring MVC y generación de páginas en el servidor con Thymeleaf. | P1–P6, con datos en memoria; cada práctica es independiente. Los enunciados de P2–P6 están en esta fase. |
| [`02-persistencia`](02-persistencia/README.md) | ORM, Hibernate, JPA, Spring Data JPA, relaciones, CRUD, consultas y pruebas de persistencia. | Guías, ejemplos y prácticas, incluida una entrega integradora. |
| [`03-login-y-sesiones`](03-login-y-sesiones/README.md) | Autenticación y autorización con Spring Security, contraseñas BCrypt, sesión HTTP, registro y roles. | P0–P2, ejemplo guiado de cookies y enunciado evaluable P3. |
| [`04-API Rest`](04-API%20Rest/README.md) | Servicios web y API REST: HTTP, JSON, persistencia, relaciones, DTO, seguridad y documentación. | P1–P4, ampliación JWT, U6P1 y proyecto integrador. |
| [`05-produccion`](05-produccion/README.md) | Consideraciones para llevar una aplicación Spring Boot más allá del entorno de desarrollo. | Material sobre evolución del esquema y puesta en producción. |
| [`06-aplicaciones-hibridas`](06-aplicaciones-hibridas/README.md) | Integración de información existente y código de terceros en aplicaciones web. | Un proyecto de ejemplo con una API externa, almacenamiento local y análisis descriptivo. |

El orden propone un recorrido didáctico, pero no obliga a cursar cada carpeta como un único programa. La fase 2 parte de conocimientos previos de bases de datos y programación; la fase 3 construye sobre Spring MVC y después añade autenticación; la fase 4 pasa de páginas HTML a servicios consumidos mediante HTTP. Las fases 5 y 6 amplían el trabajo hacia producción e integración de fuentes.

## Cómo están organizados los proyectos

- Los proyectos se ejecutan **desde su propia carpeta**, no desde la raíz como un único Spring Boot; cada miniapp puede trabajarse por separado.
- Cada proyecto Maven incluye `mvnw` y `mvnw.cmd`, que permiten usar la versión de Maven configurada sin instalarla manualmente.
- Los ejemplos web usan Spring Boot y, según su objetivo, Spring MVC, Thymeleaf, Spring Security, Spring Data JPA y MariaDB/MySQL.
- Las prácticas con base de datos suelen requerir que se prepare una base aislada. Antes de ejecutar una aplicación, consulta su README y comprueba su configuración; no apuntes proyectos docentes a bases ajenas o importantes.
- Cada README local detalla los requisitos, cómo arrancar, cómo probar y qué conceptos seguir en el código. Las instrucciones pueden variar entre prácticas.

Por ejemplo, para arrancar P1 de la fase 1 en Windows:

```powershell
Set-Location .\01-no-persistencia-ssr\p1springboot
.\mvnw.cmd spring-boot:run
```

Y para ejecutar sus pruebas:

```powershell
.\mvnw.cmd test
```

En otros proyectos, entra primero en su directorio y sigue el README correspondiente. No todas las prácticas tienen la misma configuración ni una suite de pruebas automatizadas.

## Criterio didáctico

Intento que cada ejemplo tenga un propósito acotado y permita observar el recorrido entre las capas que introduce. En los proyectos se añaden comentarios pedagógicos para explicar decisiones y conceptos nuevos, además de documentación que orienta la exploración del código. Los comentarios están dirigidos al alumnado: complementan el código, no sustituyen su lectura ni la depuración.

En las primeras fases priorizo aplicaciones pequeñas y autónomas. Más adelante se reutilizan esas bases para estudiar persistencia, seguridad y APIs. La independencia también permite que cada estudiante clone solo la miniapp que necesita y la ejecute sin tener que arrancar un conjunto de servicios o proyectos.

## Posible ampliación futura: portal de recorrido del código

Como ampliación, me gustaría crear un portal docente con un menú común para navegar por las miniaplicaciones y seguir el código en un orden de explicación didáctico. Cada recorrido podría mostrar pasos anterior/siguiente, una ruta de navegación tipo *Fase → práctica → concepto → archivo*, la explicación asociada y enlaces a los archivos relevantes.

Ese portal **no sustituiría la independencia de las miniapps**. El alumnado seguiría pudiendo clonar y ejecutar cada proyecto por separado, tal como está organizado ahora. El portal podría ser una capa opcional para recorrer el repositorio completo; si en algún momento ofreciera accesos a aplicaciones en ejecución, estas podrían seguir funcionando como proyectos separados y comunicarse mediante enlaces, sin convertirlas en un único proyecto Maven ni mezclar sus configuraciones.
