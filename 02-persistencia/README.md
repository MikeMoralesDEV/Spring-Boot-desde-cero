# Fase 2: Persistencia

Esta fase parte de lo que ya se ha trabajado en `01-no-persistencia-ssr` y de los conocimientos previos de bases de datos relacionales, SQL, JDBC, DAO, Singleton e inyección de dependencias. No pretende volver a impartir esos contenidos: el foco nuevo es el mapeo objeto-relacional y su uso en una aplicación Spring Boot.

## Índice de trabajo

1. **Introducción al ORM y al mapeo objeto-relacional** — conceptos, vocabulario y papel de JPA, Hibernate y Spring Data JPA. Material: [P1 ORM](p1-orm/01-introduccion-orm.md).
2. **Primer modelo sencillo, sin relaciones** — mapear una clase propia con Hibernate ORM y crear el esquema al iniciar. Sin servidor web, repositorios, servicios ni formularios. Ejemplo: [P2 Primer modelo](p2-PrimerModelo/README.md). Práctica: [U4P2](practicas/U4P2/README.md).
3. **Primera aplicación de persistencia** — conectar Spring Boot a MariaDB e integrar modelo, repositorio, servicio, controlador y vista en un caso completo, sin relaciones entre entidades. Material: [DriversBD](p3-SpringDataJPA/DriversBD.md). Proyecto: [Spring Data JPA](p3-SpringDataJPA/README.md).
4. **Relaciones entre entidades** — ampliar el mapeo ORM con relaciones uno-a-muchos, uno-a-uno, muchos-a-muchos y entidades intermedias. Ejemplo: [P4 Relaciones](p4-Relaciones/README.md).
5. **CRUD completo y consultas** — completar el alta, edición y borrado relacional, añadir búsqueda combinada, paginación y ordenación con `Pageable`, proyección a DTO y manejo global de excepciones. Proyecto: [P5 CRUD, Consultas y Paginación](p5-CRUD-Consultas-y-Paginacion/README.md).
6. **Ampliaciones** — pruebas de persistencia, rendimiento y diagnóstico. Guías: [Pruebas con JUnit y JPA](p99-Ampliacion/Pruebas/README.md) y [Rendimiento y diagnóstico](p99-Ampliacion/Rendimiento-y-Diagnostico/README.md). El material sobre evolución del esquema está en [05-produccion](../05-produccion/Evolucion-esquema.md).

El orden es una propuesta de organización, no un enunciado cerrado. En especial, “modelo” puede referirse al modelo del dominio, a una entidad persistente, al DTO de entrada o al `Model` MVC: las guías distinguen estos términos para evitar que se mezclen.

## Material y proyectos disponibles

- `p1-orm`: guías de estudio para el alumnado; la presentación se añadirá aparte.
- `p2-PrimerModelo`: aplicación Spring Boot mínima con una entidad Hibernate y creación automática del esquema en H2 local. No incluye capa web ni operaciones de datos.
- `practicas/U4P2`: práctica en dos apartados para generar el esquema desde un modelo formal y mapear entidades a partir de SQL.
- `p3-SpringDataJPA`: material inicial sobre los drivers de bases de datos y aplicación completa para consultar y dar de alta videojuegos con MariaDB o MySQL.
- `practicas/U4P3`: práctica individual para diseñar un modelo propio y crear una aplicación web persistente. Enunciado: [U4P3](practicas/U4P3/README.md).
- `practicas/EntregaProyectoPersistencia.md`: proyecto integrador de fin de fase 2 (tema libre o módulo del proyecto intermodular) con ≥ 3 entidades, ≥ 2 tipos de relación, CRUD completo, filtros, paginación, manejo global de errores y rúbrica completa de RA5 y RA6. Enunciado: [Entrega Proyecto Persistencia](practicas/EntregaProyectoPersistencia.md).
- `p4-Relaciones`: ejemplo comentado de relaciones ORM con un refugio de animales y generación del esquema en H2, sin web ni operaciones de datos.
- `p5-CRUD-Consultas-y-Paginacion`: aplicación web completa (Spring MVC + Thymeleaf + MariaDB/MySQL) sobre el refugio de animales con CRUD relacional, filtros combinados, paginación (`Pageable`/`Page<T>`), proyección DTO y manejo global de excepciones (`@ControllerAdvice`).
- `p99-Ampliacion/Pruebas`: guía paso a paso y proyecto de ejemplo para distinguir pruebas unitarias con Mockito de pruebas de persistencia con JUnit, Spring Data JPA y H2.
- `p99-Ampliacion/Rendimiento-y-Diagnostico`: guía conceptual para observar consultas, detectar problemas habituales y evaluar posibles mejoras antes de aplicarlas.

MariaDB es el motor de referencia de las explicaciones, pero P3 también puede ejecutarse con MySQL cambiando la URL y usando el driver JDBC correspondiente.

La configuración de Hibernate y los modos de gestión del esquema se introducen antes de P3; la guía correspondiente está en `p1-orm/02-configuracion-hibernate.md`.
