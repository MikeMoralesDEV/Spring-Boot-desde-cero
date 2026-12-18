# Spring Boot desde cero

Repositorio de prácticas progresivas con Spring Boot, Spring MVC, Thymeleaf y servicios web, organizadas por fases de aprendizaje. Cada práctica es una aplicación Maven independiente; no hay un proyecto Maven agregador ni dependencias entre prácticas.

## Fases

| Fase | Contenido | Estado |
|---|---|---|
| `01-no-persistencia-ssr` | P1–P6: aplicaciones didácticas con datos en memoria y renderizado del lado del servidor (SSR). | Disponible |
| `02-persistencia` | ORM, relaciones entre entidades y aplicaciones con persistencia. | Disponible |
| `03-login-y-sesiones` | Autenticación, login y gestión de sesiones. | P0–P2, ejemplo de cookies y práctica P3 disponibles |
| `04-API Rest` | Servicios web y API REST con Spring Boot. | P1–P4 y prácticas |
| `05-produccion` | Evolución del esquema y puesta en producción de aplicaciones Spring Boot. | Material teórico |
| `06-aplicaciones-hibridas` | Integración de repositorios de información y librerías de terceros en una aplicación web. | Proyecto de ejemplo |

Los enunciados y criterios de entrega de P2–P6 están en `01-no-persistencia-ssr`.

Cada proyecto conserva su propio `pom.xml`, wrapper de Maven, código y recursos; las pruebas dependen de cada práctica. Para iniciar P1 desde la raíz:

```powershell
cd .\01-no-persistencia-ssr\p1springboot
.\mvnw.cmd spring-boot:run
```

Para ejecutar las pruebas de esa práctica, desde su directorio:

```powershell
.\mvnw.cmd test
```

Las prácticas de las fases 2, 3 y 4 se mantienen como proyectos independientes. La fase 3 comienza con [P0: Login básico](03-login-y-sesiones/p0-login-basico/README.md), la fase 4 con [P1: Primera API REST](04-API%20Rest/p1-primera-api/README.md) y la fase 6 con el [ejemplo de integración híbrida](06-aplicaciones-hibridas/README.md).
