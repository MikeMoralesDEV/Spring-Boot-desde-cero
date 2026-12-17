# P2 — API REST con relaciones

En [P1](../p1-primera-api/README.md) construimos una API persistente: Postman envía HTTP, el controlador recibe la petición y devuelve JSON. Ahora un animal pertenece obligatoriamente a una especie existente. Varias filas de animales pueden apuntar a la misma especie: es una relación **muchos a uno** (N:1), como la trabajada con formularios en [P5 de persistencia](../../02-persistencia/p5-CRUD-Consultas-y-Paginacion/README.md). Aquí no hay vistas Thymeleaf: Postman es el cliente.

## Preparación y arranque

Requisitos: JDK 23 o superior, XAMPP con MariaDB 10.4 funcionando en `localhost:3306` y Postman. El proyecto es Maven independiente: no hay que instalar Maven si se usa el wrapper incluido. Comprueba `java -version` y `JAVA_HOME`; no basta tener instalado un JRE antiguo.

En phpMyAdmin o en la consola SQL de XAMPP crea **solo si no existe** esta base propia:

```sql
CREATE DATABASE IF NOT EXISTS p2_api_relacional
  CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

No uses las bases de P1 o P5. El usuario configurado debe tener permisos para conectarse y crear/actualizar tablas en esta base. Por defecto se usa `root` sin contraseña **solo para el entorno local de XAMPP**, no para producción. Configura tus credenciales si son diferentes. El proyecto no inserta datos de ejemplo. Hibernate usa `ddl-auto=update` para crear o actualizar tablas de esta base de prácticas: no es una herramienta de migraciones ni garantiza preservar cualquier esquema preexistente. No apuntes la aplicación a una base ajena o importante.

Desde esta carpeta, en PowerShell:

```powershell
.\mvnw.cmd spring-boot:run
```

En macOS/Linux: `./mvnw spring-boot:run`. Espera al mensaje de arranque y usa `http://localhost:8080`. Detén el proceso con Ctrl+C. Para compilar sin arrancar: `.\mvnw.cmd package`.

La configuración está en [application.properties](src/main/resources/application.properties). Puedes sustituir sus valores mediante variables de entorno antes de arrancar. Por ejemplo, con MySQL en vez de MariaDB, **crea previamente una base aislada también en ese servidor**:

```powershell
$env:DB_URL="jdbc:mysql://localhost:3306/p2_api_relacional"
$env:DB_USERNAME="tu_usuario"
$env:DB_PASSWORD="tu_contraseña"
$env:DB_DIALECT="org.hibernate.dialect.MySQLDialect"
.\mvnw.cmd spring-boot:run
```

Para MariaDB se usa por defecto `jdbc:mariadb://...` y `org.hibernate.community.dialect.MariaDBLegacyDialect`, necesario para la versión 10.4 de XAMPP. El [pom.xml](pom.xml) incluye ambos controladores JDBC y el dialecto comunitario, además de Web MVC, JPA y Validation; se elige con la URL y el dialecto, no cambiando código. Elimina las variables de la sesión PowerShell si quieres recuperar los valores predeterminados (`Remove-Item Env:DB_URL`, etc.).

## Recorrido por el código: de HTTP a la base y vuelta

1. [Aplicacion.java](src/main/java/com/example/apirelacional/Aplicacion.java): `@SpringBootApplication` arranca Spring Boot y descubre los componentes del paquete.
2. [EspecieControlador.java](src/main/java/com/example/apirelacional/EspecieControlador.java) y [AnimalControlador.java](src/main/java/com/example/apirelacional/AnimalControlador.java): `@RestController` convierte resultados en JSON. En P5, `@Controller` llenaba un `Model` y elegía una plantilla; aquí no. `@RequestMapping` fija el prefijo, `@GetMapping`, `@PostMapping`, `@PutMapping` y `@DeleteMapping` relacionan método HTTP y operación. `@PathVariable` obtiene el id de la ruta, `@RequestParam` los filtros de la URL; `@RequestBody` lee JSON y `@Valid` aplica las restricciones. `ResponseEntity` permite escoger el estado y la cabecera `Location`.
3. [Dtos.java](src/main/java/com/example/apirelacional/Dtos.java): `record` declara objetos sencillos de transporte. Sus restricciones `@NotBlank`, `@Size`, `@NotNull`, `@Min`, `@Max` y `@Positive` se comprueban antes de ejecutar el controlador. Lee la sección siguiente: son contratos distintos de las entidades.
4. [Servicio.java](src/main/java/com/example/apirelacional/Servicio.java): `@Service` separa reglas del protocolo HTTP. Busca recursos, transforma entidades a DTO y comprueba referencias. `@Transactional` agrupa operaciones; `readOnly=true` señala las de lectura. La transformación sucede dentro de la transacción: con `open-in-view=false` no debemos pedir a Hibernate una relación `LAZY` desde el controlador después de cerrarla.
5. [Animal.java](src/main/java/com/example/apirelacional/Animal.java) y [Especie.java](src/main/java/com/example/apirelacional/Especie.java): `@Entity` representa tablas; `@Id` y `@GeneratedValue` identifican filas y generan ids. `@Column` declara restricciones de columna. `@ManyToOne(fetch=LAZY, optional=false)` indica que muchos animales tienen una especie obligatoria; `@JoinColumn` crea `animales.especie_id`, clave ajena a especies. `LAZY` retrasa su carga hasta necesitarla. No hay cascada de borrado y no existe colección inversa obligatoria.
6. [AnimalRepositorio.java](src/main/java/com/example/apirelacional/AnimalRepositorio.java) y [EspecieRepositorio.java](src/main/java/com/example/apirelacional/EspecieRepositorio.java): `JpaRepository` aporta CRUD y paginación, como en P5. Los nombres `findBy...` generan consultas; `ContainingIgnoreCase` busca un fragmento sin distinguir mayúsculas, sujeto a la intercalación de la base. `@EntityGraph` carga las especies al listar animales y evita una consulta adicional por cada fila.
7. [Parametros.java](src/main/java/com/example/apirelacional/Parametros.java) valida id, límites y una lista permitida de campos de ordenación. [ErrorApi.java](src/main/java/com/example/apirelacional/ErrorApi.java) usa `@RestControllerAdvice` y `@ExceptionHandler` para traducir errores conocidos a HTTP y JSON. [ConfiguracionJson.java](src/main/java/com/example/apirelacional/ConfiguracionJson.java) y propiedades configuran un JSON estricto, como en P1.

## Entidad frente a DTO: qué entra y qué sale

Una **entidad** modela datos persistidos y relaciones para JPA; no es automáticamente el contrato público. Un **DTO de entrada** define únicamente lo que el cliente puede enviar. Un **DTO de salida** define lo que el servidor decide mostrar. Se transforman explícitamente en el servicio: no serializamos entidades ni sus proxies JPA. Esto evita que, al añadir un campo a una entidad, se exponga o se vuelva editable por accidente; también evita recorrer relaciones recursivas.

| Operación | Entrada permitida | Salida permitida |
|---|---|---|
| POST/PUT especie | `nombre` | `id`, `nombre` |
| POST/PUT animal | `nombre`, `edad`, `especieId` | `id`, `nombre`, `edad`, `especie` con solo `id`, `nombre` |
| GET especie/animal | sin cuerpo | la misma salida correspondiente |
| GET colecciones | parámetros de URL documentados | página de esos DTO y metadatos |
| DELETE | id en ruta, sin cuerpo | 204 sin cuerpo |

Ejemplo de entrada de animal (el id es de una especie ya creada):

```json
{"nombre":"Luna","edad":3,"especieId":1}
```

Salida posible:

```json
{"id":1,"nombre":"Luna","edad":3,"especie":{"id":1,"nombre":"Perro"}}
```

El identificador del animal no se acepta en POST ni PUT: lo genera la base o viene en la ruta. Tampoco se acepta `especie` anidada como entrada, ni una lista de animales dentro de especie. La respuesta no incluye `especieId` por separado ni expone campos internos. Por ejemplo, si en el futuro se añadieran una nota privada, un coste interno o datos de contacto a una entidad, **no deben incorporarse automáticamente a sus DTO públicos**; habría que decidir expresamente quién puede verlos. No existen esos campos en esta práctica.

Jackson rechaza propiedades desconocidas, tipos incorrectos, campos duplicados y JSON mal formado con 400. Por ejemplo, `{"nombre":"Luna","edad":3,"especieId":1,"id":99}`, `{"nombre":"Luna","edad":3,"especie":{"id":1}}` o un número donde se exige texto no son aceptables. Los campos obligatorios ausentes o inválidos producen también 400 con detalles. No confundir restricciones de datos con seguridad: **los DTO no autentican ni autorizan**. Esta API no tiene login; cualquiera que pueda acceder a ella puede invocar sus operaciones. No exponerla públicamente.

### Leer la sintaxis de los DTO

En [Dtos.java](src/main/java/com/example/apirelacional/Dtos.java) hay varios `record`. Por ejemplo, este fragmento es el código real de las respuestas:

```java
public record EspecieRespuesta(Long id, String nombre) {}
public record AnimalRespuesta(Long id, String nombre, Integer edad, EspecieRespuesta especie) {}
```

`record` declara un tipo Java pensado para transportar valores. Dentro de los paréntesis se enumeran sus **componentes**, cada uno con tipo y nombre. Java proporciona el constructor y métodos de lectura con esos nombres: `new EspecieRespuesta(1L, "Perro")`, `respuesta.id()` y `respuesta.nombre()`. El cuerpo `{}` está vacío porque aquí no necesitamos añadir métodos. Un `record` no crea una tabla: `EspecieRespuesta` es un DTO, mientras que `Especie` es la entidad JPA.

El DTO de entrada de animal declara los componentes `String nombre`, `Integer edad` y `Long especieId`. `Integer` y `Long` permiten representar `null`, que `@NotNull` rechaza para edad e id. Las anotaciones situadas junto a cada componente describen las reglas comprobadas por `@Valid`; por ejemplo, `@Positive` exige un id mayor que cero. El DTO declara **qué se puede recibir**, pero la existencia efectiva de esa especie se comprueba después en el servicio.

Para las colecciones, `Pagina<T>` es un record **genérico**: `T` es un marcador de tipo que se concreta al usarlo. Así, `Pagina<AnimalRespuesta>` tiene `List<AnimalRespuesta> contenido`, mientras que `Pagina<EspecieRespuesta>` tiene `List<EspecieRespuesta> contenido`. No es una letra enviada en el JSON. El método estático `public static <T> Pagina<T> desde(Page<T> page)` declara su propio `T`, recibe una página de Spring y construye una página de nuestro contrato con el mismo tipo de elementos. El operador `<>` de `new Pagina<>(...)` permite a Java deducir ese tipo. Los metadatos de página son iguales en ambos casos.

### Ejemplo completo: POST de un animal

Supongamos que en la base ya existe la especie `{"id":1,"nombre":"Perro"}`. Postman envía `POST /api/animales`, con `Content-Type: application/json` y este cuerpo:

```json
{"nombre":"Luna","edad":3,"especieId":1}
```

Sigue la petición por los archivos; los siguientes fragmentos están tomados del código real:

1. **JSON → DTO de entrada.** En [AnimalControlador.java](src/main/java/com/example/apirelacional/AnimalControlador.java), Spring usa Jackson para leer el cuerpo como `AnimalPeticion`, definido en `Dtos.java`. Las propiedades deben corresponderse con sus componentes:

   ```java
   public ResponseEntity<AnimalRespuesta> crear(@Valid @RequestBody AnimalPeticion peticion) {
       AnimalRespuesta creado = servicio.crearAnimal(peticion);
   ```

   `@RequestBody` indica dónde está el JSON; `@Valid` aplica las anotaciones del DTO antes de entrar al método. Con `id` adicional Jackson rechaza el cuerpo por propiedad desconocida; con edad 101 la validación falla. En ambos casos se responde 400 y no se llama al servicio. El DTO no escribe por sí mismo en la base.

2. **DTO → servicio → entidad.** En [Servicio.java](src/main/java/com/example/apirelacional/Servicio.java), `p.nombre()`, `p.edad()` y `p.especieId()` leen los componentes del record:

   ```java
   public AnimalRespuesta crearAnimal(AnimalPeticion p) {
       // No aceptamos una especie fabricada en el JSON: buscamos el id real.
       Especie especie = buscarEspecie(p.especieId());
       return animalDto(animales.save(new Animal(p.nombre().trim(), p.edad(), especie)));
   }
   ```

   `buscarEspecie` consulta `EspecieRepositorio` y responde 404 si no existe; no crea una especie a partir de datos del cliente. El constructor de `Animal` recibe la entidad `Especie` encontrada. El repositorio guarda el `Animal` y Hibernate escribe su relación en la clave ajena `especie_id`. El id del nuevo animal lo genera la base. `trim()` elimina espacios iniciales y finales del nombre.

3. **Entidad → DTO de salida.** Todavía en el servicio y dentro de la transacción, los métodos reales seleccionan los datos que van a viajar:

   ```java
   private EspecieRespuesta especieDto(Especie e) {
       return new EspecieRespuesta(e.getId(), e.getNombre());
   }
   private AnimalRespuesta animalDto(Animal a) {
       return new AnimalRespuesta(a.getId(), a.getNombre(), a.getEdad(), especieDto(a.getEspecie()));
   }
   ```

   En la entidad, `especie` es una referencia Java a otra entidad; la tabla de animales guarda su clave ajena. En la entrada, `especieId` es solamente el identificador que permite encontrarla. En la salida, `especie` es un **nuevo DTO anidado** construido a partir de esa relación, no el objeto JSON recibido ni la entidad original. Así se derivan su `id` y su `nombre` de la especie persistida. Si cambia el nombre de la especie, un GET posterior mostrará el nuevo nombre.

4. **DTO de salida → Jackson → HTTP.** De vuelta en el controlador:

   ```java
   URI uri = ServletUriComponentsBuilder.fromCurrentRequestUri().path("/{id}")
           .buildAndExpand(creado.id()).toUri();
   return ResponseEntity.created(uri).body(creado);
   ```

   La URI señala el animal creado, por ejemplo `http://localhost:8080/api/animales/1`. `ResponseEntity.created(uri)` fija 201 y `Location`; `body(creado)` añade el DTO. Spring utiliza Jackson para serializar ese record y el record anidado, dando un JSON como `{"id":1,"nombre":"Luna","edad":3,"especie":{"id":1,"nombre":"Perro"}}`. El id concreto depende de la base.

### Ejemplo completo: GET del mismo animal

Una petición `GET /api/animales/1` no envía cuerpo ni usa `AnimalPeticion`. En [AnimalControlador.java](src/main/java/com/example/apirelacional/AnimalControlador.java):

```java
@GetMapping("/{id}")
public AnimalRespuesta obtener(@PathVariable String id) {
    return servicio.animal(Parametros.id(id));
}
```

`@PathVariable` toma `1` de la ruta y `Parametros.id` lo valida. El servicio hace lo siguiente:

```java
@Transactional(readOnly = true)
public AnimalRespuesta animal(long id) { return animalDto(buscarAnimal(id)); }
```

`buscarAnimal` usa el repositorio para obtener la entidad o produce 404. La transformación `animalDto` y `especieDto` mostrada en el POST lee la entidad y su relación durante la transacción y crea los DTO. Spring entrega el `AnimalRespuesta` devuelto a Jackson, que lo convierte al mismo JSON de salida, ahora con estado 200. Por tanto, en GET el camino es **ruta → servicio → entidad → DTO de salida → Jackson → JSON**; no hay DTO de entrada.

### Dónde se limitan realmente los campos

La selección ocurre en varios puntos distintos:

* En **entrada**, `AnimalPeticion` y `EspeciePeticion` enumeran los componentes aceptados. La configuración de Jackson rechaza propiedades desconocidas y duplicadas; las anotaciones más `@Valid` comprueban valores. Después, el servicio decide qué hacer con esos componentes y busca la especie real.
* En **salida**, los records `AnimalRespuesta` y `EspecieRespuesta` definen la forma pública, y `animalDto` y `especieDto` deciden explícitamente qué valores de las entidades pasan a ella. Jackson serializa los DTO devueltos; no examina directamente la entidad `Animal` ni filtra sus columnas por sí solo.
* Por ejemplo, si en el futuro se añadiese a `Animal` un campo persistente `notaPrivada`, pero no se añadiese a los DTO ni al mapeo, **no aparecería** en las respuestas y un cliente que intentase enviarlo recibiría 400 como propiedad desconocida. Añadir una columna puede requerir cambios de esquema: este es un ejemplo conceptual, no una instrucción para modificar la base. El dato tampoco se establecería desde este DTO; habría que implementar deliberadamente cómo se gestiona.

Esto describe el **contrato de datos**, no la identidad del cliente. La autenticación responde «¿quién es?» y la autorización «¿puede realizar esta acción o ver este dato?». Los DTO ayudan a limitar qué acepta y muestra la API, pero no realizan esas comprobaciones. En esta práctica no hay autenticación ni autorización: mantener un campo fuera del DTO no convierte la aplicación en un servicio seguro para Internet.

## Contrato HTTP

Raíz: `http://localhost:8080`. Los ids en rutas y `especieId` son enteros positivos dentro del rango de `long`. Enviar `Content-Type: application/json` para POST y PUT. Las respuestas JSON usan UTF-8. PUT requiere todos los campos de entrada, incluso los que no cambian. Los nombres no pueden estar vacíos ni contener solo espacios, tienen máximo 80 caracteres y se guardan sin espacios al principio/final. `edad` es un entero entre 0 y 100, incluido. `especieId` debe referirse a una especie existente.

| Método y ruta | Función y respuesta correcta |
|---|---|
| `GET /api/especies` | Página de especies, 200; admite `nombre` y paginación |
| `GET /api/especies/{id}` | Una especie, 200 |
| `POST /api/especies` | `{"nombre":"Perro"}`; 201, DTO y cabecera `Location` |
| `PUT /api/especies/{id}` | `{"nombre":"Canino"}`; 200 y DTO actualizado |
| `DELETE /api/especies/{id}` | 204 sin cuerpo si no tiene animales; si está referenciada, 409 |
| `GET /api/animales` | Página de animales, 200; admite `nombre`, `especieId` y paginación |
| `GET /api/animales/{id}` | Un animal con especie resumida, 200 |
| `POST /api/animales` | JSON de animal anterior; 201, DTO y `Location` |
| `PUT /api/animales/{id}` | Todos los campos de entrada, incluido `especieId`; 200 y DTO |
| `DELETE /api/animales/{id}` | 204 sin cuerpo; no borra la especie |

Un id de recurso inexistente devuelve 404. También es 404 si `especieId` en POST/PUT animal no existe. En PUT de animal se busca primero el animal y después la especie. Un id inválido, validación fallida o JSON incorrecto produce 400. Borrar una especie con animales produce 409: primero habría que reasignarlos o borrarlos individualmente. La clave ajena en MariaDB impide borrar referencias incluso ante operaciones concurrentes; una infracción de integridad también se traduce a 409 sin exponer detalles SQL. No se hace borrado en cascada.

Los errores controlados tienen esta forma (la fecha varía; `campos` puede estar vacío):

```json
{"fecha":"2026-01-01T10:00:00Z","estado":400,"mensaje":"Revisa los campos enviados","campos":{"edad":"máximo 100"}}
```

Errores de infraestructura o rutas/métodos no contemplados pueden usar la respuesta predeterminada de Spring, no necesariamente esa forma. Un 500 no debe tratarse como validación.

### Filtros, páginas y ordenación

Los parámetros de colección son opcionales y se combinan con `&`. `nombre` busca un fragmento sin distinguir mayúsculas/minúsculas; no admite texto vacío o solo espacios y admite hasta 80 caracteres. `especieId` solo existe para animales; ambos filtros se combinan con **AND**. Un id de especie válido pero sin animales (incluso si no existe) da página vacía, no 404.

| Parámetro | Predeterminado | Valores |
|---|---|---|
| `pagina` | `0` | entero de 0 a 1.000.000; la primera es 0 |
| `tamano` | `10` | entero de 1 a 100 |
| `ordenar` | `id` | especies: `id`, `nombre`; animales: `id`, `nombre`, `edad` |
| `direccion` | `asc` | `asc` o `desc`, sin distinguir mayúsculas |

Ejemplo: `GET /api/animales?nombre=lu&especieId=1&pagina=0&tamano=2&ordenar=nombre&direccion=desc`. Un valor fuera de rango o campo de orden no permitido produce 400. Los parámetros vacíos de paginación usan el valor predeterminado de Spring. El orden añade `id` ascendente como desempate si se ordena por otro campo; las modificaciones entre peticiones pueden cambiar el contenido de páginas posteriores.

No devolvemos directamente la representación interna de `Page`, sino un DTO con forma estable:

```json
{
  "contenido":[{"id":1,"nombre":"Luna","edad":3,"especie":{"id":1,"nombre":"Perro"}}],
  "pagina":0,"tamano":10,"totalElementos":1,"totalPaginas":1,"primera":true,"ultima":true
}
```

`totalElementos` cuenta todos los resultados filtrados y `totalPaginas` depende del tamaño; una página sin resultados lleva `contenido: []`. Para cero resultados `totalPaginas` es 0. Pedir una página más allá del final también devuelve lista vacía con 200 y los totales reales. `primera` y `ultima` indican los extremos según la página y los totales.

## Comprobación manual con Postman

Para copiar las URL y los cuerpos de cada petición, consulta [Peticiones de ejemplo para Postman](Postmans%20de%20ejemplo.md).

1. Arranca MariaDB y la aplicación. En Postman crea una petición `POST http://localhost:8080/api/especies`, selecciona **Body → raw → JSON** y envía `{"nombre":"Perro"}`. Comprueba 201, JSON y `Location`; anota su id real como **E1**. Crea otra especie `{"nombre":"Gato"}` y anota **E2**.
2. `POST /api/animales`, cuerpo `{"nombre":"Luna","edad":3,"especieId":E1}` sustituyendo E1 por el número real sin comillas. Comprueba 201, `Location` e información anidada de la especie. Anota el id como **A1**. Crea otro animal con E2. `GET /api/animales/A1` y `GET /api/especies/E1` deben devolver solo los campos de salida de la tabla anterior.
3. `PUT /api/animales/A1` con todos los campos, por ejemplo `{"nombre":"Luna","edad":4,"especieId":E2}`. Comprueba que cambia la edad **y** la especie. `PUT /api/especies/E2` con `{"nombre":"Felino"}`; vuelve a consultar A1 y comprueba que muestra el nuevo nombre de especie.
4. Prueba `GET /api/animales?nombre=un`, `?especieId=E2` y ambos combinados usando ids reales. Añade `pagina=0&tamano=1&ordenar=nombre&direccion=desc`, después `pagina=1`; comprueba contenido, totales y orden. Haz también `GET /api/especies?nombre=fel&tamano=1`. Pide página 999 para observar una página vacía.
5. Con el animal aún asociado a E2, `DELETE /api/especies/E2` debe dar 409. Vuelve a consultar animal y especie: ambos siguen existiendo. Prueba 404 con un id positivo inexistente tanto en GET como en `especieId` del POST; prueba 400 con edad 101, nombre vacío, `id` extra, `especie` anidada, campos duplicados, tipo incorrecto y `tamano=101`. Observa `estado`, `mensaje` y `campos`; no deben persistirse entradas rechazadas.
6. Para comprobar persistencia, detén y vuelve a arrancar la aplicación y consulta A1 y E2: siguen ahí en la misma base. Finalmente borra con DELETE **solo los animales creados en esta práctica**, comprueba 204 y 404 posterior; borra después E1 y E2 y comprueba 204. Nunca borres datos de otros usuarios ni bases compartidas. Reiniciar la aplicación no borra registros.

En la pestaña **Params** de Postman puedes introducir cada clave y valor por separado; en **Headers** puedes ver `Location`. Cambia siempre los marcadores E1/E2/A1 por los ids reales, que no tienen por qué comenzar en 1.
