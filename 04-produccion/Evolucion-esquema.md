# Evolución del esquema de una base de datos

## El problema

Durante el desarrollo es cómodo dejar que Hibernate cree las tablas a partir de las entidades. Pero una aplicación en uso ya tiene datos que deben conservarse. Si una nueva versión cambia el modelo —por ejemplo, añade una columna obligatoria—, también hay que adaptar la base de datos de forma controlada.

El esquema de la base de datos evoluciona junto con la aplicación. En un equipo de trabajo es importante que los cambios sean conocidos, repetibles y aplicables en el orden correcto en los distintos entornos.

## Por qué no basta con `create` o `update`

- `spring.jpa.hibernate.ddl-auto=create` vuelve a crear las tablas al arrancar. Puede eliminar las tablas y los datos existentes.
- `create-drop` también elimina el esquema al cerrar la aplicación.
- `update` intenta ajustar el esquema automáticamente, pero no ofrece un historial revisable de cambios ni permite controlar con precisión cada transformación de datos.
- `validate` comprueba si el mapeo de las entidades coincide con el esquema, pero no lo modifica.

`create` resulta útil en ejemplos y bases desechables. `update` puede facilitar pruebas locales. En producción, el equipo debe saber exactamente qué cambios se aplicarán antes de arrancar la nueva versión.

## Migraciones

Una migración es un cambio versionado del esquema, normalmente expresado mediante un archivo SQL. Cada migración describe una modificación concreta y se aplica una sola vez, siguiendo un orden.

Por ejemplo, una primera versión podría crear la tabla de actividades:

```sql
CREATE TABLE actividad (
    id BIGINT NOT NULL AUTO_INCREMENT,
    titulo VARCHAR(80) NOT NULL,
    PRIMARY KEY (id)
);
```

Una versión posterior podría añadir una columna con un valor inicial para los registros existentes:

```sql
ALTER TABLE actividad
    ADD COLUMN inscripcion_abierta BOOLEAN NOT NULL DEFAULT TRUE;
```

La migración incluye el cambio necesario para la base existente; no se limita a describir cómo debería quedar el modelo Java. Antes de quitar el valor por defecto, renombrar columnas o eliminar datos, el equipo debe considerar cómo se desplegará la nueva versión y si hay datos que transformar o conservar.

## Herramientas de migración

Herramientas como **Flyway** y **Liquibase** ayudan a ejecutar y registrar migraciones. Flyway, por ejemplo, utiliza archivos SQL con nombres ordenados como `V1__crear_actividad.sql` y `V2__anadir_inscripcion_abierta.sql`. Mantiene un historial de migraciones aplicadas para evitar ejecutar cada cambio repetidamente.

No es necesario incorporar una herramienta de migración en los proyectos introductorios. La idea importante es separar dos responsabilidades:

- **JPA/Hibernate** mapea entidades y puede validar que el esquema concuerda con ellas.
- **Una herramienta de migraciones** aplica los cambios versionados que el equipo ha preparado para el esquema.

En un entorno controlado, la aplicación puede usar `ddl-auto=validate` para comprobar el esquema sin modificarlo, mientras las migraciones gestionan su evolución.

## Flujo habitual en un equipo

1. Se cambia el modelo y se prepara una migración para la base existente.
2. Se revisa el SQL y se comprueba sobre una copia o una base de pruebas.
3. La migración se guarda junto al código y se comparte mediante el control de versiones.
4. En cada entorno, la herramienta aplica las migraciones que aún no se habían ejecutado.
5. Se despliega la versión de la aplicación compatible con el nuevo esquema y se verifica su funcionamiento.

Los detalles del orden pueden depender de la estrategia de despliegue. En sistemas con usuarios activos, a veces se necesitan cambios graduales para que la versión anterior y la nueva puedan convivir durante la actualización.

## Ideas clave

- El esquema también forma parte del producto y debe evolucionar junto con el código.
- No se debe probar `create` sobre datos que se quieran conservar.
- La generación automática es útil para aprender; no sustituye a un plan de cambios para una base con datos reales.
- Una migración debe ser explícita, revisable y probada antes de aplicarse a producción.
