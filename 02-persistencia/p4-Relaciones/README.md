# P4 — Relaciones entre entidades

Este proyecto sirve para explicar y observar cómo Hibernate traduce relaciones del modelo Java en claves foráneas y tablas. El dominio es un refugio de animales; no hay aplicación web, repositorios ni operaciones CRUD: al arrancar, Spring Boot descubre las entidades y Hibernate genera el esquema en H2.

## Mapa del modelo

| Relación | Mapeo | Dónde se guarda la clave |
|---|---|---|
| Una `Especie` tiene varios `Animal` | `Especie` `@OneToMany`; `Animal` `@ManyToOne` | `animal.especie_id`; `Animal` es propietario |
| Un `Animal` tiene cero o un `ExpedienteVeterinario` | `Animal` `@OneToOne(mappedBy=...)`; expediente `@OneToOne` | `expediente_veterinario.animal_id`, único; el expediente es propietario |
| Adoptantes solicitan animales | `Adoptante` y `Animal` tienen `@OneToMany`; `SolicitudAdopcion` tiene dos `@ManyToOne` | `solicitud_adopcion.adoptante_id` y `animal_id`; la solicitud es la entidad intermedia |
| Un `Animal` tiene varias `Etiqueta` y viceversa | `Animal` `@ManyToMany`; etiqueta `@ManyToMany(mappedBy=...)` | Tabla de unión `animal_etiqueta`; `Animal` es propietario |

`mappedBy` señala el atributo Java que contiene la relación propietaria; no es un nombre de columna. El lado propietario define la clave foránea o tabla de unión. Las colecciones se inicializan vacías para que el modelo pueda usarlas sin asignar previamente una colección.

`SolicitudAdopcion` es una entidad porque la relación adoptante-animal tiene fecha y estado propios. Su restricción única compuesta evita duplicar una solicitud de la misma persona para el mismo animal. En cambio, la tabla `animal_etiqueta` representa una asociación sin datos propios y por eso no tiene entidad Java.

Las enumeraciones se guardan como texto mediante `EnumType.STRING`, evitando que la base almacene posiciones numéricas que podrían cambiar al reordenar los valores. Lombok genera getters y setters; no se generan `equals`, `hashCode` ni `toString` sobre relaciones, porque las asociaciones bidireccionales podrían provocar recursión.

## Ejecutar y observar el esquema

Requisitos: Java 23. La base H2 está configurada como archivo local en `data/p4-refugio`; no hace falta instalar un servidor de base de datos.

Desde esta carpeta, ejecuta el comando; después de generar el esquema, el proceso termina por sí solo:

```powershell
.\mvnw.cmd spring-boot:run
```

Al arrancar, Hibernate ejecuta el DDL y la aplicación termina por sí sola, sin páginas web. Observa los mensajes SQL en consola o abre el archivo H2 con una herramienta compatible. Deben aparecer las seis tablas de entidad, las claves foráneas, la clave única de `expediente_veterinario.animal_id`, la unicidad compuesta de las solicitudes y la tabla `animal_etiqueta`.

## Abrir la base de datos visualmente

La aplicación guarda H2 en `data/p4-refugio.mv.db`. Arráncala al menos una vez para que Hibernate cree el esquema. Como no tiene servidor web ni procesos que la mantengan activa, termina por sí sola después del arranque; cuando el comando haya finalizado, ya puedes abrir el archivo desde una herramienta externa. No hace falta detenerla manualmente.

### IntelliJ IDEA

1. Abre la ventana **Database** (`View > Tool Windows > Database`).
2. Pulsa **+ > Data Source > H2**. Si IntelliJ solicita el controlador, acepta descargarlo.
3. Selecciona el modo **Embedded** y configura:
   - **File:** la ruta absoluta a `02-persistencia/p4-Relaciones/data/p4-refugio` (sin `.mv.db`).
   - **User:** `sa`.
   - **Password:** vacío.
4. Pulsa **Test Connection** y luego **OK**. Expande la conexión y el esquema `PUBLIC` para consultar las tablas y sus relaciones.

También se puede usar directamente la URL JDBC, sustituyendo la ruta por la ubicación absoluta del proyecto:

```text
jdbc:h2:file:D:/ruta/al/proyecto/02-persistencia/p4-Relaciones/data/p4-refugio
```

### H2 Console

Si tienes disponible la herramienta **H2 Console**, selecciona el controlador **Generic H2 (Embedded)** y completa:

- **JDBC URL:** `jdbc:h2:file:D:/ruta/al/proyecto/02-persistencia/p4-Relaciones/data/p4-refugio`
- **User Name:** `sa`
- **Password:** déjala vacía.

Pulsa **Connect** para explorar las tablas del esquema `PUBLIC`. Usa barras `/` en la URL de JDBC, también en Windows.

## Alcance deliberado

La propiedad `spring.jpa.hibernate.ddl-auto=create` recrea las tablas al iniciar; se usa para mostrar el mapeo, no para conservar datos. No hay cascadas ni configuración de carga explícita: Hibernate aplica los valores por defecto de JPA. El efecto de las cascadas, la carga diferida y las operaciones sobre entidades se estudiará cuando se realice persistencia efectiva.
