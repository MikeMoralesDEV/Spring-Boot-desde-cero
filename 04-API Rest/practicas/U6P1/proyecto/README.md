# Biblioteca MVC — proyecto de partida

Aplicación independiente de ejemplo para [U6P1](../enunciado.md): CRUD de
libros con Spring Boot 4.1.1, Java 23, Spring MVC, Thymeleaf y JPA. No contiene
una API REST: el ejercicio consiste en construirla a partir de este proyecto.

## Preparación

1. Instala JDK 23 y MariaDB o MySQL. Maven se obtiene con el wrapper.
2. Usa una instalación local de prácticas. **Comprueba que no existe una base
   ajena llamada `u6p1_biblioteca` antes de ejecutar el script.** Si existe,
   cambia ese nombre tanto en las sentencias `CREATE DATABASE` y `USE` de
   `sql/biblioteca.sql` como en `DB_URL`. Utiliza una base nueva y aislada.
3. Ejecuta `sql/biblioteca.sql` completo en tu cliente SQL (por ejemplo,
   impórtalo desde phpMyAdmin o ejecuta `mysql -u TU_USUARIO -p < sql/biblioteca.sql`
   en la consola del sistema desde `proyecto`). Necesitas permisos para crear
   la base y sus tablas. En PowerShell importa el archivo desde un cliente SQL
   o utiliza `Get-Content -Raw sql\biblioteca.sql | mysql -u TU_USUARIO -p`.
4. Configura la conexión y ejecuta el proyecto desde `proyecto`:

   ```powershell
   $env:DB_USERNAME="tu_usuario"
   $env:DB_PASSWORD="tu_contraseña"
   .\mvnw.cmd spring-boot:run
   ```

   En macOS/Linux: `export DB_USERNAME=tu_usuario`, configura `DB_PASSWORD`
   y ejecuta `./mvnw spring-boot:run`. No subas contraseñas reales a Git.
   Por defecto se usa `jdbc:mariadb://localhost:3306/u6p1_biblioteca`,
   usuario `root` y contraseña vacía; cambia los valores para tu instalación.
   `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `DB_DIALECT` y `SERVER_PORT` permiten
   configurar la conexión y el puerto. Para MySQL, por ejemplo, usa
   `DB_URL=jdbc:mysql://localhost:3306/u6p1_biblioteca` y
   `DB_DIALECT=org.hibernate.dialect.MySQLDialect`.
5. Abre <http://localhost:8086/libros> (o el puerto configurado). Puedes
   listar, añadir, editar y eliminar libros; los cambios se guardan en la base.
   Título y autor son obligatorios y admiten hasta 100 caracteres.

El script crea únicamente la base de ejemplo y su tabla si no existen; no usa
`DROP` ni sobrescribe filas existentes. Si se vuelve a ejecutar, inserta los
identificadores de ejemplo 1 y 2 que falten, pero **no reinicia** el contenido.
No ejecutes el script sobre datos ajenos ni compartas una base con otros
proyectos. La aplicación modifica y elimina libros de la base configurada;
verifica la URL antes de probar. `ddl-auto=validate` comprueba el esquema sin
generarlo ni modificarlo. Para repetir desde cero usa otra base nueva y cambia
su nombre en el script y la URL.

## Recorrido del código

El código está organizado por responsabilidad dentro de `src/main/java/com/example/u6p1`:
[`controlador/LibroControlador.java`](src/main/java/com/example/u6p1/controlador/LibroControlador.java)
prepara páginas y procesa formularios;
[`servicio/LibroServicio.java`](src/main/java/com/example/u6p1/servicio/LibroServicio.java)
coordina las operaciones;
[`repositorio/LibroRepositorio.java`](src/main/java/com/example/u6p1/repositorio/LibroRepositorio.java)
accede a la tabla `libro` y [`modelo/Libro.java`](src/main/java/com/example/u6p1/modelo/Libro.java)
es la entidad JPA. [`dto/LibroFormulario.java`](src/main/java/com/example/u6p1/dto/LibroFormulario.java)
valida la entrada de la vista. Las plantillas están en
[`src/main/resources/templates`](src/main/resources/templates).
