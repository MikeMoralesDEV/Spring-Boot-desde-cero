# Entrega Fase 2 — Proyecto integrador con persistencia relacional

## Criterios de evaluación de esta práctica

La calificación se asignará **por criterio**: cada criterio evaluado en las tablas se calificará de forma independiente con una nota de **0 a 10**. Aunque en este proyecto aplicarás lo trabajado en `01-no-persistencia-ssr` (rutas, DTOs, formularios, validación y Thymeleaf), lo evaluado aquí corresponde íntegramente a los resultados de aprendizaje **RA5** y **RA6**.

No se exigen pruebas automatizadas (JUnit/Mockito): en esta práctica, **probar el código significa verificarlo ejecutando la aplicación y usando el depurador del IDE, la consola SQL y las herramientas del navegador**, dejando constancia en los comentarios del código mediante pequeños *checklists* de comprobación.

### Resultado de aprendizaje 5

| Criterio de evaluación | Evidencia práctica que se evaluará en el proyecto |
|---|---|
| **a)** Se han identificado las ventajas de separar la lógica de negocio de los aspectos de presentación de la aplicación. | Los controladores no acceden a repositorios ni contienen reglas de negocio; la lógica y las transacciones viven en `@Service` y la vista solo presenta datos. Comentarios en servicio y controlador señalan un ejemplo concreto de esa separación. |
| **b)** Se han analizado y utilizado mecanismos y frameworks que permiten realizar esta separación y sus características principales. | Uso coordinado de **Spring MVC**, **Thymeleaf** (con fragmentos reutilizables), **capa `@Service`**, **DTOs** de entrada/salida y **Spring Data JPA** sin mezclar responsabilidades. |
| **c)** Se han utilizado objetos y controles en el servidor para generar el aspecto visual en el cliente. | El controlador prepara en `Model` objetos `Page<DTO>`, colecciones de selectores y mensajes; Thymeleaf genera dinámicamente tablas paginadas, etiquetas de estado, enlaces `@{...}` y vistas de error escapando valores con `th:text`. |
| **d)** Se han utilizado formularios generados de forma dinámica para responder a los eventos de la aplicación web. | Formularios `POST` de alta/edición con `th:object`/`th:field`, `<select>` dinámicos cargados desde BD, validación con `@Valid` + `BindingResult` (conservando datos y repoblando selectores si hay error) y formulario `GET` de búsqueda/filtrado. |
| **e)** Se han identificado y aplicado los parámetros relativos a la configuración de la aplicación web. | `application.properties` configurado con variables de entorno para MariaDB/MySQL (`DB_URL`, `DB_USERNAME`, `DB_PASSWORD`), `ddl-auto=update`, `open-in-view=false`, `show-sql=true` y `@PageableDefault`. |
| **f)** Se han escrito aplicaciones web con mantenimiento de estado y separación de la lógica de negocio. | La aplicación mantiene y transforma el estado persistente del dominio en la base de datos (altas, ediciones, borrados y al menos una transición explícita de estado de negocio ejecutada en `@Service` dentro de `@Transactional`), conservando además los parámetros de filtrado/paginación en la URL y usando `POST/Redirect/GET`. |
| **g)** Se han aplicado los principios y patrones de diseño de la programación orientada a objetos. | Aplicación observable en el código de inyección por constructor, SRP por capas, patrón Repositorio, Servicio, DTO y manejo centralizado de excepciones (`@ControllerAdvice`), señalados brevemente en comentarios. |
| **h)** Se han probado y documentado el código. | Comentarios con *checklists* de depuración en puntos clave del código (breakpoints, SQL observado, casos HTTP probados) y `README.md` claro para arrancar y validar el proyecto. |

### Resultado de aprendizaje 6

| Criterio de evaluación | Evidencia práctica que se evaluará en el proyecto |
|---|---|
| **a)** Se han analizado las tecnologías que permiten el acceso mediante programación a la información disponible en almacenes de datos. | Uso práctico de la pila **JDBC + JPA/Hibernate + Spring Data JPA** combinando en el repositorio al menos dos estrategias reales (por ejemplo, una *Derived Query* y una `@Query` JPQL con proyección DTO o `@EntityGraph`), anotando en comentarios el SQL generado por Hibernate y cómo se evita N+1 con `open-in-view=false`. |
| **b)** Se han creado aplicaciones que establezcan conexiones con bases de datos. | Base de datos local creada en MariaDB/MySQL, conexión funcional desde Spring Boot mediante `DataSource` configurado sin contraseñas fijas en Git y precarga inicial idempotente con `CommandLineRunner`. |
| **c)** Se ha recuperado información almacenada en bases de datos. | Consultas Spring Data JPA con listado paginado y ordenable (`Pageable`), filtro combinado por texto y relación, carga individual por `id` (con error 404 si no existe) y listados de entidades padre para selectores. |
| **d)** Se ha publicado en aplicaciones web la información recuperada. | Vistas Thymeleaf que muestran registros con datos de sus entidades relacionadas sin `LazyInitializationException`, paginación navegable conservando filtros, formato legible de fechas/números/estados y escapado seguro. |
| **e)** Se han utilizado conjuntos de datos para almacenar la información. | Modelo relacional propio con **al menos 3 entidades JPA** y **al menos 2 tipos de relación** (`1:N`/`N:1` + `N:M` o `1:1`), anotaciones correctas (`@JoinColumn`, `mappedBy`, `EnumType.STRING`, restricciones) y persistencia comprobada tras reiniciar. |
| **f)** Se han creado aplicaciones web que permitan la actualización y la eliminación de información disponible en una base de datos. | Edición completa y cambio de estado guardados en BD (`@Transactional`), borrado mediante `POST` y control de integridad referencial (`DataIntegrityViolationException` capturada en `@ControllerAdvice` con vista HTTP `409`). |
| **g)** Se han probado y documentado las aplicaciones web. | Verificación mediante depuración y pruebas manuales de los casos de aceptación (CRUD, validación, reinicio, `404` y `409`), documentada en los *checklists* de comentarios del código y en el `README.md` del proyecto. |

---

## Enunciado

Diseña y desarrolla una aplicación web Spring Boot de **temática libre** con persistencia relacional en **MariaDB o MySQL**. Puedes elegir un dominio que te interese o aprovechar este proyecto para construir un módulo real (acotado al alcance de esta fase) de tu **proyecto intermodular de fin de ciclo formativo**.

La aplicación debe seguir la arquitectura y buenas prácticas trabajadas en `02-persistencia` (en especial en `p3-SpringDataJPA`, `p4-Relaciones` y `p5-CRUD-Consultas-y-Paginacion`): separación estricta por capas, modelo relacional bien mapeado, DTOs, `open-in-view=false`, consultas filtradas con paginación y manejo global de excepciones.

**No se incluyen** en esta entrega inicio de sesión, control de sesiones de usuario ni Spring Security (corresponden a la fase `03-login-y-sesiones`).

---

## Objetivos de evaluación

- Diseñar e implementar un modelo relacional propio con al menos **3 entidades** y **2 tipos de relación ORM** distintos.
- Mantener la separación MVC + Servicio + Repositorio + DTO con `spring.jpa.open-in-view=false` y `FetchType.LAZY` sin provocar `LazyInitializationException` ni consultas N+1.
- Implementar un CRUD relacional completo (alta, consulta filtrada y paginada, edición, transición de estado y borrado seguro por `POST`).
- Gestionar errores de dominio (`404`) y de integridad referencial (`409`) de forma centralizada con `@ControllerAdvice`.
- Depurar la aplicación con el IDE, observar el SQL generado por Hibernate y documentar las comprobaciones mediante *checklists* en los comentarios del código.

---

## Requisitos funcionales

### 1. Modelo relacional libre (mínimo 3 entidades y 2 relaciones)

1. Propón un dominio propio (por ejemplo: biblioteca, clínica, club deportivo, taller, gestor de incidencias, tienda, eventos o parte de tu proyecto intermodular).
2. Define **como mínimo 3 entidades JPA** conectadas mediante **al menos dos tipos de relación distintos** vistos en `p4-Relaciones`:
   - Obligatoria una relación **uno-a-muchos / muchos-a-uno (`1:N` / `N:1`)** entre una entidad padre (categoría, departamento, autor, especie, etc.) y una entidad principal.
   - Obligatoria al menos otra relación adicional: **muchos-a-muchos (`N:M`)** (pura con `@JoinTable` o mediante entidad intermedia si tiene atributos propios) **o uno-a-uno (`1:1`)**.
3. Configura las relaciones `@ManyToOne` y `@OneToOne` propietarias con `fetch = FetchType.LAZY`.
4. Incluye al menos un `enum` mapeado con `@Enumerated(EnumType.STRING)` que represente el estado del registro principal (por ejemplo: `BORRADOR / PUBLICADO / ARCHIVADO`, `PENDIENTE / EN_CURSO / RESUELTA`, `DISPONIBLE / RESERVADO / PRESTADO`, etc.).
5. No añadas `CascadeType.REMOVE` en la relación `1:N` de la entidad padre para que la base de datos proteja la integridad referencial al intentar borrar una categoría que todavía tenga hijos asociados.

### 2. Precarga inicial idempotente y persistencia real

6. Configura la conexión a **MariaDB o MySQL** usando `spring.jpa.hibernate.ddl-auto=update` y variables de entorno (`DB_URL`, `DB_USERNAME`, `DB_PASSWORD`). Nunca subas contraseñas reales a Git.
7. Crea un `CommandLineRunner` que, comprobando `count() == 0`, precargue automáticamente datos semilla realistas suficientes para probar la paginación desde el primer arranque (**mínimo 20–25 registros** repartidos en al menos **3–4 categorías**, dejando una categoría vacía para poder probar un borrado correcto).

### 3. Listado paginado, filtrado y ordenable

8. Implementa la ruta principal de listado con:
   - Paginación y ordenación mediante `Pageable` y `@PageableDefault`.
   - Búsqueda combinada con **al menos dos criterios opcionales**: texto parcial insensible a mayúsculas y filtro por entidad padre (o estado).
   - Proyección a un **DTO de salida** (`record` o clase DTO) o `@EntityGraph`, garantizando compatibilidad con `spring.jpa.open-in-view=false` y evitando el problema N+1.
   - Enlaces de paginación y cabeceras ordenables en Thymeleaf que **conserven los filtros aplicados** en la URL (`page`, `size`, `sort` y parámetros de búsqueda).
9. Combina en tus repositorios al menos **una *Derived Query*** (por ejemplo, para ordenar opciones de `<select>` o comprobar duplicados) y **una consulta `@Query` JPQL** (para el listado filtrado y paginado con `countQuery` explícito).

### 4. CRUD relacional y mantenimiento del estado en BD

10. **Alta y edición de la entidad principal** mediante formulario Thymeleaf (`th:object`, `th:field`) con:
    - DTO de entrada propio (no uses la entidad directamente en el formulario).
    - `<select>` (y checkboxes/selector múltiple si usas `N:M`) cargados desde base de datos.
    - Validaciones de Jakarta Validation (`@NotBlank`, `@NotNull`, `@Size`, rangos, fechas, etc.) y `BindingResult` en el controlador.
    - **Recarga obligatoria** de las listas del modelo (`<select>`, enums) cuando la validación falle, manteniendo los valores introducidos por el usuario.
    - Patrón `POST/Redirect/GET` al guardar o actualizar correctamente.
11. **Cambio de estado de negocio (mantenimiento de estado en BD):** además de la edición completa, incluye al menos una acción rápida `POST` en el listado o detalle (por ejemplo, *Completar*, *Reservar*, *Archivar*, *Cambiar disponibilidad*) que actualice el estado del registro en la base de datos mediante un método específico del `@Service` dentro de `@Transactional`.
12. **Borrado seguro:** todas las acciones de eliminación deben enviarse mediante formulario `POST` (nunca enlaces `GET`).
13. **Gestión mínima de la entidad padre:** incluye una vista para listar y crear registros de la entidad padre (mostrando cuántos hijos tiene cada uno) y un botón `POST` para eliminarla, de forma que puedas probar tanto un borrado exitoso (categoría vacía) como una violación de integridad referencial (categoría con hijos).

### 5. Manejo global de excepciones y vistas

14. Define al menos una excepción de negocio propia (`RecursoNoEncontradoException`) y una clase `@ControllerAdvice` que capture:
    - `RecursoNoEncontradoException` → vista limpia con estado HTTP **404**.
    - `DataIntegrityViolationException` → vista limpia con estado HTTP **409** explicando el conflicto de integridad referencial o unicidad.
15. Utiliza al menos un fragmento común de Thymeleaf (`th:fragment` / `th:replace`) para cabecera, navegación y pie, y estilos CSS propios legibles en escritorio y móvil.

---

## Ejemplos de comentarios con *checklist* de depuración

Como en esta práctica **no se piden tests automatizados**, demostrarás la comprobación y depuración del código directamente mediante **comentarios breves de verificación** en las clases clave tras probar cada flujo con el **depurador del IDE (breakpoints)**, la consola SQL (`show-sql=true`) y las herramientas de red del navegador.

No pongas estos *checklists* como texto genérico copiado sin comprobar: marca únicamente lo que hayas ejecutado y observado en tu proyecto.

### Ejemplo 1 — En el controlador (depuración de binding, validación y rutas)

```java
/*
 * [CHECKLIST DE DEPURACIÓN — Controlador]
 * - Breakpoint en crear(): verificado con datos inválidos que BindingResult.hasErrors() es true
 *   y que se recargan las opciones de <select> antes de devolver el formulario.
 * - Comprobado en Network del navegador que el alta válida responde 302 (POST/Redirect/GET).
 * - Probado GET /recurso/9999/editar: lanza RecursoNoEncontradoException y devuelve HTTP 404.
 * - Patrón aplicado: separación MVC (sin llamadas a Repository) + DTO de entrada.
 */
@PostMapping("/elementos")
public String crear(@Valid @ModelAttribute("formulario") ElementoFormulario formulario,
                    BindingResult resultado, Model model) {
    ...
}
```

### Ejemplo 2 — En el servicio (depuración de transacciones, estado y lazy loading)

```java
/*
 * [CHECKLIST DE DEPURACIÓN — Servicio]
 * - Breakpoint en cambiarEstado(): comprobado que la entidad llega gestionada dentro de
 *   @Transactional y que Hibernate ejecuta el UPDATE al cerrar el método (dirty checking).
 * - Breakpoint en obtenerParaEditar(): verificado que la relación LAZY se lee antes de salir
 *   de la transacción (con open-in-view=false no salta LazyInitializationException en la vista).
 * - Patrón aplicado: Capa de Servicio + Inyección por constructor + SRP.
 */
@Transactional
public void cambiarEstado(Long id, EstadoElemento nuevoEstado) {
    ...
}
```

### Ejemplo 3 — En el repositorio (análisis práctico del acceso a datos y SQL)

```java
/*
 * [CHECKLIST DE DEPURACIÓN — Repositorio y acceso a datos]
 * - Pila observada: Spring Data JPA -> Hibernate ORM -> JDBC Driver (MariaDB/MySQL).
 * - Consola SQL (show-sql=true): al cargar el listado paginado de 8 filas solo se ejecutan
 *   2 consultas (1 SELECT con JOIN proyectado al DTO + 1 SELECT COUNT), sin problema N+1.
 * - Comprobado que paginación + filtros conservan totalElements y totalPages correctamente.
 */
@Query(value = "...", countQuery = "...")
Page<ElementoListadoDto> buscarConFiltros(...);
```

### Ejemplo 4 — En `@ControllerAdvice` (depuración de errores 404 y 409)

```java
/*
 * [CHECKLIST DE DEPURACIÓN — Manejo global de errores]
 * - Breakpoint en manejarIntegridadReferencial(): probado borrado de categoría con registros
 *   asociados; confirmada captura de DataIntegrityViolationException y respuesta HTTP 409.
 * - Probado borrado de categoría vacía: se elimina correctamente y redirige con HTTP 302.
 */
@ExceptionHandler(DataIntegrityViolationException.class)
public ModelAndView manejarIntegridadReferencial(DataIntegrityViolationException ex) {
    ...
}
```

---

## Requisitos técnicos y límites

- Proyecto Maven independiente con **Java 23** y **Spring Boot 4.x** (misma base que `p3`/`p4`/`p5`).
- Dependencias: `spring-boot-starter-webmvc`, `spring-boot-starter-thymeleaf`, `spring-boot-starter-data-jpa`, `spring-boot-starter-validation`, driver de MariaDB/MySQL y `lombok` (si lo usas).
- En entidades JPA usa `@Getter`, `@Setter` y `@NoArgsConstructor`, **nunca `@Data`** (por la recursión y `equals`/`hashCode` con relaciones).
- Usa `th:text` (nunca `th:utext`) para mostrar valores introducidos por el usuario.
- Mantén `spring.jpa.open-in-view=false` en `application.properties`.
- **No añadas** login, sesiones HTTP de usuario, Spring Security ni suites de tests automatizados.

---

## Criterios de aceptación

Antes de entregar, depura y comprueba manualmente todos estos casos:

| Prueba manual / depuración | Resultado esperado |
|---|---|
| Arrancar contra BD vacía | Se crean las tablas y `CommandLineRunner` carga los datos semilla. |
| Reiniciar la aplicación | Los datos creados/editados permanecen y la precarga no duplica registros. |
| Navegar entre páginas y ordenar columnas | Cambian los resultados manteniendo el texto buscado y el filtro seleccionado. |
| Enviar formulario de alta con errores | Vuelve al formulario con mensajes de error, datos conservados y `<select>` poblados. |
| Editar un registro existente | Los cambios se guardan en BD y se reflejan en el listado tras reiniciar. |
| Ejecutar acción rápida de cambio de estado | El estado cambia en BD mediante `@Transactional` y se actualiza su indicador visual. |
| Solicitar `/entidad/9999/editar` | Respuesta HTTP `404` con tu vista personalizada (sin Whitelabel Error Page). |
| Eliminar categoría vacía vs con hijos | La vacía se borra; la que tiene hijos muestra vista limpia con HTTP `409`. |
| Revisar consola SQL al listar una página | No hay consultas N+1 (un `SELECT` para datos + un `COUNT` para la página). |
| Introducir `<script>alert(1)</script>` en un campo | Thymeleaf lo escapa como texto literal al mostrarlo con `th:text`. |

---

## Entrega

Entrega el proyecto Spring Boot completo y ejecutable, incluyendo:

- Todo el código Java organizado por paquetes (`modelo`, `dto`, `repositorio`, `servicio`, `controlador`, `excepcion`, `config`) con comentarios pertinentes y los *checklists* de depuración cumplimentados.
- Plantillas Thymeleaf (incluyendo fragmentos comunes y vistas de error `404` / `409`) y CSS propio.
- Un `README.md` en la raíz de tu proyecto que incluya:
  1. Descripción del dominio elegido y diagrama o tabla breve de las **entidades y relaciones**.
  2. Script SQL de creación de la base de datos vacía y cómo configurar `DB_URL`, `DB_USERNAME` y `DB_PASSWORD` para ejecutarlo.
  3. Rutas principales de la aplicación y resumen de qué hace cada capa (y qué tecnologías de acceso a datos intervienen).
  4. Qué casos del *checklist* se han depurado y comprobado.

---

## Calificación por criterio

Se asignará **una nota independiente de 0 a 10 a cada uno de los 15 criterios evaluados**. La entrega debe compilar y arrancar conectada a MariaDB/MySQL para poder evaluarse.

| Resultado de aprendizaje | Criterio | Evidencia para asignar la nota | Nota (0-10) |
|---|---|---|---:|
| RA5 | a) Ventajas de separar lógica y presentación | La lógica y transacciones residen en `@Service`; el controlador no accede a repositorios y los comentarios justifican la separación con un ejemplo real del proyecto. | /10 |
| RA5 | b) Mecanismos y frameworks de separación | Uso correcto y coordinado de Spring MVC, Thymeleaf (con fragmentos), capa `@Service`, DTOs y Spring Data JPA. | /10 |
| RA5 | c) Objetos y controles en servidor | Preparación del `Model` (`Page<DTO>`, selectores, mensajes) y generación segura del HTML en servidor con `th:text` y enlaces `@{...}`. | /10 |
| RA5 | d) Formularios dinámicos | Formularios de alta/edición con `<select>` dinámicos, validación `@Valid`/`BindingResult` con recarga de opciones ante errores y formulario `GET` de filtros. | /10 |
| RA5 | e) Configuración de la aplicación web | `application.properties` sin contraseñas fijas (variables de entorno), `ddl-auto=update`, `open-in-view=false`, `show-sql` y `@PageableDefault`. | /10 |
| RA5 | f) Mantenimiento de estado y separación | Persistencia y transiciones de estado de negocio en BD ejecutadas desde `@Service` (`@Transactional`), conservando filtros/paginación en URL y PRG. | /10 |
| RA5 | g) Principios y patrones OO | Aplicación real de inyección por constructor, SRP por capas, Repositorio, Servicio, DTO y `@ControllerAdvice`, identificados en comentarios. | /10 |
| RA5 | h) Prueba y documentación del código | Comentarios con *checklists* de depuración veraces en las clases clave y `README.md` completo para ejecutar y entender el proyecto. | /10 |
| RA6 | a) Tecnologías de acceso a almacenes | Integración práctica de JDBC + JPA/Hibernate + Spring Data JPA usando al menos dos estrategias de consulta (*Derived Query* + `@Query` JPQL/DTO o `@EntityGraph`) y análisis del SQL generado. | /10 |
| RA6 | b) Conexión con bases de datos | Conexión funcional a MariaDB/MySQL y precarga idempotente inicial mediante `CommandLineRunner`. | /10 |
| RA6 | c) Recuperación de información | Listado paginado y ordenable (`Pageable`), búsqueda combinada por texto y relación, carga por `id` con control `404` y consultas para selectores. | /10 |
| RA6 | d) Publicación en la aplicación web | Renderizado completo en Thymeleaf de datos relacionados sin `LazyInitializationException`, paginación que conserva filtros y formato legible. | /10 |
| RA6 | e) Conjuntos de datos para almacenar | Modelo relacional propio con ≥ 3 entidades y ≥ 2 tipos de relación (`1:N` + `N:M` o `1:1`), anotaciones JPA correctas y persistencia tras reinicio. | /10 |
| RA6 | f) Actualización y eliminación | Edición y cambio de estado persistidos, borrado por `POST` y gestión de integridad referencial (`DataIntegrityViolationException` → `409`). | /10 |
| RA6 | g) Prueba y documentación web | Comprobación mediante depuración del IDE y casos de aceptación (`404`, `409`, validación, paginación, reinicio) documentada en comentarios y `README.md`. | /10 |
