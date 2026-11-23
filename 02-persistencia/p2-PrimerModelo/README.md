# P2: Primer modelo y mapeo ORM

Aplicación Spring Boot didáctica para ver cómo una clase Java sencilla se mapea a una tabla con las anotaciones de Jakarta Persistence e Hibernate ORM.

El único resultado al iniciar la aplicación es que Hibernate cree la base local H2 y la tabla `recursos`. La base se guarda en archivos dentro de `data`. No hay servidor web ni página de inicio.

La práctica está limitada intencionadamente al **mapeo y la creación del esquema**: no hay controlador, interfaz de repositorio, servicio, DAO, formulario, carga de filas ni operaciones de consulta o modificación. Spring Boot configura JPA e Hibernate automáticamente a partir de las dependencias y propiedades; no se añade una clase de configuración propia.

## Lombok

Lombok genera métodos Java repetitivos durante la compilación:

- `@Getter` genera getters para los atributos.
- `@Setter` genera setters.
- `@NoArgsConstructor` genera el constructor sin argumentos que JPA necesita para reconstruir entidades.

`@Data` sí incluye `@Getter` y `@Setter`, pero también genera `equals`, `hashCode` y `toString`; **no** genera el constructor vacío. En entidades conviene elegir las anotaciones necesarias: una igualdad generada a partir de atributos mutables o de un identificador que aparece al persistir puede dar resultados inesperados, y un `toString` generado puede ser problemático cuando el modelo incorpora relaciones. Por eso esta clase usa `@Getter`, `@Setter` y `@NoArgsConstructor`, sin `@Data`.

El proyecto configura Lombok como procesador de anotaciones de Maven. Algunos IDE requieren habilitar el procesamiento de anotaciones para mostrar correctamente los métodos generados durante el análisis del código.

## Creación del esquema

La propiedad `spring.jpa.hibernate.ddl-auto=create` pide a Hibernate crear las tablas mapeadas al arrancar. En este proyecto la URL de H2 crea también la base local si todavía no existe. **`create` puede eliminar y volver a crear tablas, por lo que los datos anteriores no se conservan.** Se usa aquí para observar la creación automática; no es una configuración para una aplicación con datos que se quieran conservar.

H2 crea la base de datos local en archivo sin instalar ni iniciar un servidor externo. Aunque la dependencia de Spring Boot se llama `spring-boot-starter-data-jpa`, el proyecto no declara ni utiliza repositorios Spring Data: se usa para la integración y auto-configuración de JPA/Hibernate. No se ha añadido una consola web ni configuración para motores alternativos.

## Ejecutar

Desde esta carpeta, inicia la aplicación con:

```powershell
.\mvnw.cmd spring-boot:run
```

Al iniciar, revisa los registros de Hibernate para observar la conexión y la creación de la tabla. La aplicación termina por sí sola después de arrancar; no ofrece páginas web ni incluye pruebas automatizadas.

## Abrir la base de datos visualmente

La aplicación guarda H2 en `data/p2-primer-modelo.mv.db`. Arráncala al menos una vez para que Hibernate cree el esquema. Como no tiene servidor web ni procesos que la mantengan activa, termina por sí sola después del arranque; cuando el comando haya finalizado, ya puedes abrir el archivo desde una herramienta externa. No hace falta detenerla manualmente.

### IntelliJ IDEA

1. Abre la ventana **Database** (`View > Tool Windows > Database`).
2. Pulsa **+ > Data Source > H2**. Si IntelliJ solicita el controlador, acepta descargarlo.
3. Selecciona el modo **Embedded** y configura:
   - **File:** la ruta absoluta a `02-persistencia/p2-PrimerModelo/data/p2-primer-modelo` (sin `.mv.db`).
   - **User:** `sa`.
   - **Password:** vacío.
4. Pulsa **Test Connection** y luego **OK**. Expande la conexión y el esquema `PUBLIC` para consultar la tabla `recursos`.

También se puede usar directamente la URL JDBC, sustituyendo la ruta por la ubicación absoluta del proyecto:

```text
jdbc:h2:file:D:/ruta/al/proyecto/02-persistencia/p2-PrimerModelo/data/p2-primer-modelo
```

### H2 Console

Si tienes disponible la herramienta **H2 Console**, selecciona el controlador **Generic H2 (Embedded)** y completa:

- **JDBC URL:** `jdbc:h2:file:D:/ruta/al/proyecto/02-persistencia/p2-PrimerModelo/data/p2-primer-modelo`
- **User Name:** `sa`
- **Password:** déjala vacía.

Pulsa **Connect** para explorar las tablas del esquema `PUBLIC`. Usa barras `/` en la URL de JDBC, también en Windows.
