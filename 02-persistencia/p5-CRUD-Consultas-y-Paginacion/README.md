# P5 — CRUD relacional, consultas filtradas, paginación y excepciones

Aplicación web Spring Boot (Spring MVC + Thymeleaf + Spring Data JPA + MariaDB/MySQL) que cierra la fase de persistencia integrando en un mismo proyecto:

- **CRUD relacional completo** (crear, listar, editar y eliminar animales asignando su `Especie` mediante `<select>`).
- **Gestión de la entidad padre (`Especie`)** para comprobar en la práctica la integridad referencial.
- **Búsqueda combinada** en JPQL (texto insensible a mayúsculas + filtro opcional por especie).
- **Paginación y ordenación** con `Pageable`, `@PageableDefault` y `Page<T>`.
- **Proyección a DTO** compatible con `spring.jpa.open-in-view=false` y `FetchType.LAZY`.
- **Manejo global de excepciones** con `@ControllerAdvice` y vistas limpias de error `404` y `409`.

Continúa el dominio del refugio de animales iniciado en [P4 Relaciones](../p4-Relaciones/README.md) y mantiene la arquitectura por capas vista en [P3 Spring Data JPA](../p3-SpringDataJPA/README.md).

---

## Requisitos y ejecución

- **Java 23**
- **MariaDB Server** o **MySQL Server** en ejecución.
- Una base de datos vacía llamada `refugio_animales`:

```sql
CREATE DATABASE refugio_animales
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;
```

Al igual que en P3, por defecto utiliza `jdbc:mariadb://localhost:3306/refugio_animales` con usuario `root` y contraseña vacía. Puedes sobrescribir la conexión con variables de entorno sin tocar `application.properties`:

```powershell
$env:DB_URL = "jdbc:mariadb://localhost:3306/refugio_animales"
$env:DB_USERNAME = "tu_usuario"
$env:DB_PASSWORD = "tu_password"
```

*(Si usas MySQL, cambia el prefijo de `DB_URL` a `jdbc:mysql://...`; el `pom.xml` incluye ambos drivers).*

Inicia la aplicación desde esta carpeta:

```powershell
.\mvnw.cmd spring-boot:run
```

Abre [http://localhost:8080](http://localhost:8080) (redirige automáticamente a `/animales`).

---

## Datos semilla idempotentes (`CommandLineRunner`)

Para probar la paginación y los filtros desde el primer arranque, `DatosInicialesRunner` precarga **5 especies** (`Perro`, `Gato`, `Conejo`, `Ave` y `Tortuga`) y **28 animales**.

¿Por qué se usa un `CommandLineRunner` en lugar de `data.sql`?
Con `spring.jpa.hibernate.ddl-auto=update`, las tablas y los datos se conservan entre reinicios. Un archivo `data.sql` con sentencias `INSERT` fijas volvería a ejecutarse en el segundo arranque y fallaría por duplicar nombres únicos de especie. Al comprobar `if (especieRepositorio.count() > 0)` dentro de `DatosInicialesRunner`, la carga es **idempotente**: solo se ejecuta la primera vez que la base está vacía.

*(La especie `Tortuga` se crea intencionadamente sin animales para que puedas comprobar tanto un borrado válido como un error de integridad referencial al intentar borrar `Perro` o `Gato`).*

---

## Conceptos clave de esta práctica

### 1. `open-in-view=false`, `FetchType.LAZY` y `@Transactional`: por qué usamos DTOs

En `application.properties` está configurado `spring.jpa.open-in-view=false`, y en `Animal` la relación con `Especie` usa `FetchType.LAZY`:

```java
@ManyToOne(fetch = FetchType.LAZY, optional = false)
@JoinColumn(name = "especie_id", nullable = false)
private Especie especie;
```

Con `open-in-view=false`, la sesión de Hibernate **se abre al entrar en el método `@Transactional` del servicio y se cierra al salir de él**, antes de que Thymeleaf empiece a generar el HTML. Por tanto, `@Transactional(readOnly = true)` en el servicio **no permite** que la vista acceda después a asociaciones `LAZY` sin cargar; si pasáramos la entidad `Animal` directamente y la plantilla hiciera `${animal.especie.nombre}`, saltaría `LazyInitializationException`.

En Spring Data JPA hay dos formas limpias de resolverlo manteniendo `open-in-view=false`:

#### Opción utilizada en este proyecto: proyección directa a DTO (`Page<AnimalListadoDto>`)
En `AnimalRepositorio.buscarConFiltros(...)`, la consulta JPQL construye directamente el `record` `AnimalListadoDto`:

```java
SELECT new com.example.p5crud.dto.AnimalListadoDto(
    a.id, a.nombre, a.fechaNacimientoAproximada,
    a.sexo, a.estadoAdopcion, e.id, e.nombre
)
FROM Animal a
JOIN a.especie e
```

Ventajas:
- Hibernate ejecuta **una única consulta `SELECT` con `JOIN`** (más el `COUNT` de la paginación), evitando tanto `LazyInitializationException` como el problema **N+1**.
- Solo se transfieren de la base de datos las columnas que la pantalla necesita.
- En el caso de la edición (`AnimalServicio.obtenerParaEditar(id)`), el servicio lee `animal.getEspecie().getId()` **dentro** de `@Transactional(readOnly = true)` y devuelve `AnimalFormulario`, desacoplando por completo la capa web de los proxies de Hibernate.

#### Alternativa habitual: `@EntityGraph` sobre `Page<Animal>`
Otra estrategia muy frecuente si prefieres devolver la entidad `Animal` en lugar de un DTO consiste en anotar el método del repositorio con `@EntityGraph`:

```java
@EntityGraph(attributePaths = "especie")
@Query("SELECT a FROM Animal a WHERE ...")
Page<Animal> buscarEntidadesConFiltros(..., Pageable pageable);
```

`@EntityGraph(attributePaths = "especie")` indica a Hibernate que, para esa consulta concreta, cargue `especie` mediante un `JOIN` en el mismo `SELECT`, manteniendo `FetchType.LAZY` en el resto de la aplicación.
- **Cuándo usar `@EntityGraph`:** cuando ya trabajas con entidades en la vista y necesitas cargar una o varias relaciones concretas en una consulta puntual sin crear un DTO nuevo.
- **Cuándo preferir `Page<DTO>`:** cuando quieres desacoplar la capa web/API de las entidades JPA, evitar exponer relaciones completas y proyectar solo los campos necesarios (como hacemos en P5).

*(Puedes ampliar este tema en la guía [Rendimiento y diagnóstico](../p99-Ampliacion/Rendimiento-y-Diagnostico/README.md)).*

---

### 2. Búsqueda combinada con filtros opcionales en JPQL

En `AnimalRepositorio`, una única consulta resuelve a la vez la ausencia de filtros, la búsqueda solo por texto, solo por especie o ambos combinados:

```sql
WHERE (:texto IS NULL OR LOWER(a.nombre) LIKE LOWER(CONCAT('%', :texto, '%')))
  AND (:especieId IS NULL OR e.id = :especieId)
```

- `AnimalServicio` convierte cualquier cadena vacía o de espacios en `null` antes de llamar al repositorio.
- Si `:texto` es `null`, el primer bloque se cumple para todas las filas; si tiene valor, `LOWER(...) LIKE LOWER(...)` busca coincidencias parciales sin distinguir mayúsculas.
- Al usar `SELECT new ...`, definimos explícitamente `countQuery` para que Spring Data JPA calcule el total de filas y páginas sin ambigüedades al contar.

---

### 3. Paginación y ordenación (`Pageable`, `@PageableDefault` y `Page<T>`)

Spring MVC construye automáticamente un objeto `Pageable` a partir de la URL:
`GET /animales?page=1&size=8&sort=nombre,desc&texto=lu&especieId=1`

En `AnimalControlador`:
```java
@PageableDefault(size = 8, sort = "nombre", direction = Sort.Direction.ASC) Pageable pageable
```

El resultado `Page<AnimalListadoDto>` aporta tanto los elementos de la página actual (`pagina.content`) como los metadatos necesarios para la interfaz (`totalElements`, `totalPages`, `number`, `size`, `first`, `last`).

En la plantilla `animales/lista.html`:
- El formulario de filtrado usa `method="get"` para que los criterios viajen en la URL y no incluye el campo `page`, de modo que cada nueva búsqueda vuelve a la página `0`.
- Todos los enlaces de paginación y de ordenación por columnas reenvían `texto`, `especieId`, `size` y `sort`, evitando perder los filtros al cambiar de página.

> **Nota de transición hacia APIs REST:**
> En la siguiente etapa, cuando construyas un `@RestController` que devuelva JSON en lugar de HTML, **reutilizarás exactamente la misma firma en el servicio**:
> ```java
> Page<AnimalListadoDto> pagina = animalServicio.buscarPaginado(texto, especieId, pageable);
> ```
> Mientras un `@Controller` SSR mete esa `pagina` en el `Model` de Thymeleaf, un `@RestController` la devuelve directamente (`return ResponseEntity.ok(pagina);` o mapeando `Page<Entidad>` con `pagina.map(MiDto::desdeEntidad)`). Jackson serializará automáticamente `content`, `totalElements`, `totalPages`, `number` y `size` en JSON, sin tocar ni el repositorio ni el servicio.

---

### 4. CRUD relacional y validación con `<select>`

- **Alta y edición compartiendo formulario (`animales/formulario.html`):** usa `AnimalFormulario` con `@NotBlank`, `@NotNull`, `@Size`, `@PastOrPresent` y `@DateTimeFormat(iso = DateTimeFormat.ISO.DATE)` para `<input type="date">`.
- **Recarga obligatoria tras errores:** cuando `@Valid` detecta errores en `BindingResult`, el controlador vuelve a llamar a `cargarOpcionesFormulario(...)` para repoblar `especies`, `sexos` y `estados` antes de devolver la vista; si no lo hiciera, los `<select>` aparecerían vacíos.
- **Edición con `dirty checking`:** en `AnimalServicio.actualizar(...)`, al modificar los atributos de la entidad `Animal` cargada dentro de `@Transactional`, Hibernate detecta los cambios y genera el `UPDATE` correspondiente.
- **Borrado seguro:** los botones de eliminar envían formularios `POST` (`/animales/{id}/eliminar` y `/especies/{id}/eliminar`), nunca enlaces `GET`.

---

### 5. Manejo global de excepciones (`@ControllerAdvice`)

`ManejadorGlobalExcepciones` centraliza los errores de toda la aplicación para no duplicar `try/catch` en cada controlador ni mostrar la página genérica de Spring:

- `RecursoNoEncontradoException` → devuelve la vista `error/404.html` con estado HTTP **404 (`NOT_FOUND`)**.
- `DataIntegrityViolationException` → devuelve la vista `error/integridad.html` con estado HTTP **409 (`CONFLICT`)** cuando la base de datos bloquea una operación por clave foránea o restricción única.
  - En `EspecieServicio.eliminar(id)` se llama explícitamente a `especieRepositorio.flush()` para que Hibernate envíe el `DELETE` en ese instante y quede claro dónde salta la excepción cuando una especie aún tiene animales.

---

## Guía rápida para probar todo en el navegador

1. **Paginación y ordenación:** navega por las páginas 1–4 en `/animales`, cambia el tamaño de página (`5`, `8`, `12`) y haz clic en las cabeceras `Nombre`, `Especie`, `Fecha nac. aprox.` o `Estado`.
2. **Filtros combinados:** busca `"a"` y selecciona `"Gato"`; pasa a la página 2 y comprueba en la barra de direcciones que `texto` y `especieId` se mantienen.
3. **Validación en formulario:** entra en **Nuevo animal**, deja el nombre vacío o introduce una fecha futura y pulsa guardar; verifica que aparecen los mensajes de error y el `<select>` de especies sigue completo.
4. **Edición y error 404:** edita un animal cualquiera y luego prueba manualmente `http://localhost:8080/animales/9999/editar` en el navegador para comprobar la vista `404`.
5. **Integridad referencial (409 vs borrado correcto):** entra en **Especies** (`/especies`):
   - Pulsa **Eliminar** en **Tortuga** (`0 animales`): se borrará correctamente.
   - Pulsa **Eliminar** en **Perro** (`10 animales`): MariaDB/MySQL bloqueará el `DELETE` por la FK `animal.especie_id` y verás la vista limpia `409 Conflict`.

---

## Recorrido del código

1. `modelo/Especie.java` y `modelo/Animal.java`: relación `1:N` / `N:1` con `FetchType.LAZY` y sin cascada de borrado.
2. `dto/AnimalListadoDto.java`, `dto/AnimalFormulario.java`, `dto/EspecieListadoDto.java`, `dto/EspecieFormulario.java`: separación entre datos de entrada, datos proyectados de salida y entidades JPA.
3. `repositorio/AnimalRepositorio.java` y `repositorio/EspecieRepositorio.java`: consultas JPQL con proyección constructor, filtros opcionales y `Pageable`.
4. `servicio/AnimalServicio.java` y `servicio/EspecieServicio.java`: demarcación transaccional (`@Transactional` / `readOnly = true`) y conversión entre entidades y DTOs.
5. `excepcion/RecursoNoEncontradoException.java` y `excepcion/ManejadorGlobalExcepciones.java`: gestión centralizada con `@ControllerAdvice`.
6. `controlador/AnimalControlador.java` y `controlador/EspecieControlador.java`: rutas CRUD, `@PageableDefault`, `BindingResult` y `POST/Redirect/GET`.
7. `config/DatosInicialesRunner.java`: precarga idempotente de especies y 28 animales.
8. `templates/` y `static/css/refugio.css`: vistas Thymeleaf modularizadas con fragmentos comunes.

---

## Ejercicios propuestos de ampliación

1. **Filtro adicional por `EstadoAdopcion`:** añade un tercer filtro opcional (`DISPONIBLE`, `RESERVADO`, `ADOPTADO`) en la barra de búsqueda, en el `AnimalControlador` y en la consulta JPQL de `AnimalRepositorio`.
2. **Cambiar de `Page<DTO>` a `@EntityGraph` en una rama de prueba:** crea una consulta alternativa en `AnimalRepositorio` con `@EntityGraph(attributePaths = "especie")` que devuelva `Page<Animal>`, observa en consola que el SQL ejecutado también evita el N+1 y compáralo con la proyección `SELECT new`.
3. **Cambio rápido de estado sin entrar en edición:** añade un botón en cada fila del listado (por ejemplo, *"Marcar como adoptado"* vía `POST /animales/{id}/adoptar`) que actualice solo el estado dentro de una transacción.
4. **Añadir pruebas automatizadas:** siguiendo la guía de [Pruebas con JUnit y JPA](../p99-Ampliacion/Pruebas/README.md), incorpora `spring-boot-starter-test` y escribe pruebas `@DataJpaTest` para verificar `buscarConFiltros` con H2 y pruebas `MockMvc` para comprobar la respuesta `404` de `ManejadorGlobalExcepciones`.
