# P1 · Primera API REST: animales del refugio

En esta práctica crearás peticiones a una aplicación que guarda animales en MariaDB o MySQL y devuelve datos, en lugar de páginas HTML. Partimos de lo que ya conoces de Spring MVC, entidades, repositorios, servicios y persistencia. El código de la API está preparado para que lo recorras y lo relaciones con lo anterior.

Usaremos **Postman** como cliente: es el programa desde el que enviaremos peticiones y observaremos respuestas. Esta aplicación no tiene autenticación ni usa Thymeleaf.

## 1. Antes de programar: servicios web y REST

### ¿Qué es un servicio web?

Hasta ahora el navegador pedía una página y nuestra aplicación generaba HTML con Thymeleaf. Un **servicio web** permite que un programa se comunique con otro a través de la red. Por ejemplo, Postman puede pedir los animales a nuestra aplicación y recibir sus datos, sin recibir una página.

Una **API** es una interfaz: establece qué operaciones puede solicitar otro programa y cómo utilizarlas. Nuestro servicio ofrece una API web para consultar, crear, modificar y borrar animales: estas cuatro operaciones se conocen como **CRUD** (*Create, Read, Update, Delete*).

La descripción de las direcciones, los datos que se envían y las respuestas esperadas forma el **contrato** de la API. Si varios clientes conocen ese contrato, pueden aprovechar la misma lógica de negocio y los mismos datos sin copiar el código del servidor. Además de Postman, podrían existir una aplicación móvil u otro servidor como clientes; no vamos a construirlos en esta práctica.

> Esta API no comprueba quién hace las peticiones. Úsala solo en un entorno local de confianza y no la expongas directamente en Internet.

### ¿Qué viaja entre Postman y Spring?

**HTTP** es el protocolo que usaremos para intercambiar mensajes. En una **petición**, el cliente indica, entre otras cosas:

- **Método**: qué tipo de operación solicita, por ejemplo `GET` o `POST`.
- **URL**: a qué dirección se dirige.
- **Cabeceras** (*headers*): información adicional. Por ejemplo, `Content-Type: application/json` indica que el cuerpo enviado está en formato JSON.
- **Cuerpo** (*body*): los datos enviados, cuando la operación los necesita. Por ejemplo, los datos de un animal al crearlo.

El servidor devuelve una **respuesta** con un **código de estado** (por ejemplo, `200` o `404`), cabeceras y, cuando corresponde, un cuerpo. El código indica el resultado de la petición; el cuerpo puede contener datos o una explicación del error.

**JSON** es un formato de texto para representar datos. Un objeto se escribe entre llaves y contiene pares de nombre y valor:

```json
{"nombre":"Luna","especie":"Perro","edad":3}
```

Aquí `nombre` y `especie` contienen cadenas entre comillas dobles y `edad` contiene un número. Un valor también puede ser `true`, `false` o `null`; una lista se escribe entre corchetes, por ejemplo `[{"nombre":"Luna"},{"nombre":"Sol"}]`. `[]` es una lista vacía. JSON no es un objeto Java ni una tabla de la base de datos: es texto que ambos programas pueden intercambiar.

### ¿Quién convierte JSON y Java? Jackson

**Jackson** es una biblioteca que Spring Boot incorpora mediante sus dependencias para trabajar con JSON. En este proyecto Spring la utiliza por nosotros:

1. Al recibir un POST, Jackson **lee el texto JSON** del cuerpo y construye un objeto Java `AnimalPeticion`. A esta conversión se la llama *deserialización*.
2. Al responder, Jackson **convierte el objeto Java** `AnimalRespuesta`, o una lista de ellos, en texto JSON. A esta conversión se la llama *serialización*.

No escribimos manualmente cada llave ni llamamos a Jackson desde el controlador. Spring coordina la lectura y escritura; Jackson hace la conversión. Puedes ver qué objetos se usan y qué ocurre entre ambos pasos en el [recorrido por el código](#5-recorrido-por-el-código-del-cliente-a-la-base-y-vuelta).

### REST y recursos

**REST** es un estilo para diseñar sistemas que se comunican en red. En esta API identificamos **recursos** —los animales— mediante direcciones y utilizamos métodos HTTP para operar sobre ellos. HTTP y JSON son opciones habituales para una API de este tipo, pero no son sinónimos de REST. Usaremos este ejemplo para entender sus ideas básicas, sin asumir que una ruta con JSON cumple automáticamente todas las restricciones de REST.

Existe también **SOAP**, un protocolo de mensajería diferente que utiliza mensajes XML y puede funcionar sobre HTTP. Se menciona como alternativa; no necesitas instalarlo ni usarlo aquí.

### URL, métodos y respuestas

Un **endpoint** es un punto de acceso de la API para una operación; en la práctica lo identificamos mediante un método HTTP y una ruta. En `http://localhost:8080/api/animales/1`, `http` es el protocolo, `localhost` tu equipo, `8080` el puerto, `/api/animales` la colección y `1` el identificador de un animal. `{id}` en la tabla es un marcador: sustitúyelo por un identificador real, sin llaves.

| Método | Ruta | Acción | Éxito |
|---|---|---|---|
| GET | `/api/animales` | Listar por id ascendente | 200 con array, incluso `[]` |
| GET | `/api/animales/{id}` | Consultar uno | 200 con objeto |
| POST | `/api/animales` | Crear con cuerpo JSON | 201 con objeto y cabecera `Location` |
| PUT | `/api/animales/{id}` | Sustituir todos los campos editables | 200 con objeto |
| DELETE | `/api/animales/{id}` | Eliminar | 204 sin cuerpo |

Los códigos más importantes aquí son: **200** operación correcta, **201** recurso creado, **204** operación correcta sin cuerpo, **400** petición inválida, **404** animal inexistente, **405** método no admitido, **415** formato de contenido no admitido y **500** fallo interno del servidor. El id debe ser un entero positivo dentro del rango de `Long`. No confundas un fallo de base de datos con un animal inexistente: normalmente el primero dará 500, no 404. Para los errores previstos de validación, cuerpo, id y animal inexistente usamos un JSON propio; otros errores los resuelve Spring y pueden tener otra estructura.

GET consulta sin modificar; POST crea; PUT requiere todos los campos editables y no crea si falta el id; DELETE elimina. PUT y DELETE son **idempotentes**: repetir la misma petición tiene el mismo efecto final sobre los datos, aunque la respuesta pueda cambiar. Por ejemplo, el primer DELETE elimina y el segundo responde 404 porque el animal ya no existe.

## 2. Preparar y arrancar en Windows

1. Instala **JDK 23**, Postman y MariaDB/MySQL. Comprueba `java -version` y `echo $env:JAVA_HOME` en PowerShell; si hace falta apunta `JAVA_HOME` a tu JDK 23 y antepone `$env:JAVA_HOME\bin` al `PATH`. El *wrapper* (`mvnw.cmd`) permite ejecutar la versión de Maven del proyecto y la descarga si es necesario; requiere conexión la primera vez.
2. Inicia MariaDB en XAMPP, normalmente en `localhost:3306`. El ejemplo presupone `root` sin contraseña **solo en local**. Crea una base aislada y vacía, por ejemplo desde la pestaña SQL de phpMyAdmin o el cliente MariaDB:

   ```sql
   CREATE DATABASE p1_api_rest CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
   ```

   Si ya existe, **no la reutilices sin comprobar su contenido**: elige otra base vacía y cambia `DB_URL`. No borres bases ni tablas ajenas. `spring.jpa.hibernate.ddl-auto=update` crea o ajusta la tabla `animales` en la base indicada y conserva los datos entre reinicios, pero modifica el esquema; es una comodidad docente, no un sistema de migraciones de producción.
3. En PowerShell, desde la raíz del repositorio:

   ```powershell
   Set-Location '04-API Rest\p1-primera-api'
   .\mvnw.cmd spring-boot:run
   ```

   Espera a `Started PrimeraApiApplication`. El puerto predeterminado es 8080. Deja esta ventana abierta; detén el servidor con Ctrl+C. `.\mvnw.cmd package` compila y empaqueta; no hay tests automáticos.

La configuración está en [`src\main\resources\application.properties`](src/main/resources/application.properties). Por defecto usa `jdbc:mariadb://localhost:3306/p1_api_rest`, `root`, contraseña vacía y el dialecto comunitario `MariaDBLegacyDialect`, adecuado para MariaDB 10.4 de XAMPP. El **dialecto** indica a Hibernate cómo adaptar el SQL al motor de base de datos. Hibernate puede mostrar advertencias por tratarse de una versión antigua de MariaDB.

Si tu instalación difiere, configura variables **en la misma ventana PowerShell antes de arrancar**, sin incluir credenciales reales en archivos versionados:

```powershell
$env:DB_URL='jdbc:mariadb://localhost:3306/otra_base_vacia'
$env:DB_USERNAME='tu_usuario'
$env:DB_PASSWORD='tu_contraseña'
.\mvnw.cmd spring-boot:run
```

Para MySQL compatible, crea primero la base aislada en ese servidor y cambia **tanto** la URL como el dialecto (el conector MySQL también está incluido):

```powershell
$env:DB_URL='jdbc:mysql://localhost:3306/p1_api_rest'
$env:DB_USERNAME='tu_usuario'
$env:DB_PASSWORD='tu_contraseña'
$env:DB_DIALECT='org.hibernate.dialect.MySQLDialect'
.\mvnw.cmd spring-boot:run
```

Para MariaDB 10.4 vuelve a establecer `DB_DIALECT` como `org.hibernate.community.dialect.MariaDBLegacyDialect` o elimina esa variable con `Remove-Item Env:DB_DIALECT`. Estas variables permanecen en la ventana actual. Si falla el arranque, revisa versión de Java, servidor/puerto, existencia de la base, permisos, contraseña y dialecto. Si el puerto 8080 está ocupado, detén solo tu proceso o usa `.\mvnw.cmd spring-boot:run "-Dspring-boot.run.arguments=--server.port=8081"` y adapta las URL.

## 3. Consumir y verificar con Postman

También tienes las URL y cuerpos listos para copiar en [Peticiones de ejemplo para Postman](Postmans%20de%20ejemplo.md).

Con la aplicación arrancada, en Postman crea una petición con **New → HTTP**, elige el método a la izquierda de la URL y pulsa **Send**. Para POST y PUT selecciona **Body → raw → JSON** y escribe el texto del ejemplo; Postman enviará `Content-Type: application/json`. En la respuesta observa **Status** (código), **Body** (cuerpo) y **Headers** (cabeceras). Las siguientes comprobaciones son secuenciales; usa siempre el id real devuelto, no supongas que es 1. Los datos se guardan realmente en la base indicada.

1. **Listado inicial**: GET `http://localhost:8080/api/animales` → `200 OK`, `[]` si la tabla está vacía.
2. **Crear**: POST `http://localhost:8080/api/animales` con:

   ```json
   {"nombre":"Luna","especie":"Perro","edad":3}
   ```

   Respuesta `201 Created`, por ejemplo:

   ```json
   {"id":1,"nombre":"Luna","especie":"Perro","edad":3}
   ```

   En **Headers**, `Location` apunta al nuevo recurso, por ejemplo `http://localhost:8080/api/animales/1`. El servidor genera el id. Crea otro animal para comprobar el listado.
3. **Leer**: GET `http://localhost:8080/api/animales/1` → `200` y el objeto, sustituyendo `1` por tu id. GET de la colección devuelve ambos objetos en un array. Detén y arranca la aplicación: los registros siguen ahí.
4. **Actualizar**: PUT `http://localhost:8080/api/animales/1`, Body → raw → JSON:

   ```json
   {"nombre":"Luna","especie":"Perro","edad":4}
   ```

   Devuelve `200` con el objeto completo y el mismo id. GET confirma el cambio. PUT no es una actualización parcial: envía siempre los tres campos.
5. **Eliminar**: DELETE `http://localhost:8080/api/animales/1` → `204 No Content` sin cuerpo. GET del mismo id y repetir DELETE → `404`. El listado ya no lo contiene.

### Comprobar errores y límites

`nombre` es obligatorio y admite hasta 80 caracteres; `especie`, hasta 40. Ambos deben ser cadenas no vacías ni compuestas solo de espacios; se recortan espacios al guardar. `edad` es obligatoria, un número entero entre 0 y 100, incluidos. Los límites de longitud se comprueban antes de recortar. No se admiten campos adicionales, ni enviar el id en POST/PUT, ni cadenas numéricas para la edad, ni números/booleanos como nombre o especie.

* POST `{}` → `400`, por ejemplo (la fecha cambia):

  ```json
  {"fecha":"2026-01-01T10:00:00Z","estado":400,"mensaje":"Revisa los campos enviados","campos":{"edad":"es obligatoria","especie":"es obligatoria","nombre":"es obligatorio"}}
  ```

* Prueba `{"nombre":" ","especie":"Gato","edad":-1}`, edad `101`, nombre de 81 caracteres y edad `null`: cada uno produce `400` con los campos afectados. También prueba los extremos válidos 0 y 100.
* Prueba cuerpo ausente, JSON mal cerrado, claves repetidas, `{"nombre":"Luna","especie":"Perro","edad":1.5}`, edad `"3"`, nombre `12` o añadir `"id":1`: `400` por cuerpo inválido. El mensaje es general y no expone detalles internos.
* GET `/api/animales/abc`, `/0`, `/-1` o un entero mayor que `9223372036854775807` → `400`. GET de un id positivo inexistente, por ejemplo `/9223372036854775807`, → `404` con `mensaje` y `campos: {}`. PUT y DELETE con id inexistente también devuelven 404, siempre que el cuerpo de PUT sea válido.
* Envía POST con `Content-Type: text/plain` y un cuerpo: `415`. Usa un método no soportado, como PATCH en un id: `405`. No confundas esos errores HTTP con un animal inexistente.

Opcionalmente abre phpMyAdmin, selecciona **solo** `p1_api_rest` y consulta `SELECT * FROM animales;` para observar los efectos del CRUD. Si se usa otra base, selecciónala explícitamente. Nunca es necesario borrar tablas ni bases.

## 4. De MVC con vistas a API

En MVC con Thymeleaf, un controlador como este ejemplo simplificado coloca datos en el `Model` y devuelve el **nombre de una vista**; Thymeleaf genera HTML. Puedes comparar el ejemplo con el método `listar` del [controlador de animales de P5 de persistencia](../../02-persistencia/p5-CRUD-Consultas-y-Paginacion/src/main/java/com/example/p5crud/controlador/AnimalControlador.java), que además incluye filtros y paginación:

```java
@Controller
class PaginaAnimales {
    @GetMapping("/animales")
    String listar(Model model) {
        model.addAttribute("animales", servicio.listar());
        return "animales/lista"; // plantilla Thymeleaf
    }
}
```

Aquí el controlador REST devuelve datos, no el nombre de una plantilla:

```java
@RestController
@RequestMapping("/api/animales")
class AnimalController {
    @GetMapping
    List<AnimalRespuesta> listar() {
        return service.listar(); // Spring/Jackson escribe JSON en el cuerpo HTTP
    }
}
```

Son fragmentos simplificados para comparar, no una copia literal de P5 ni de esta API. `@RestController` combina la función de controlador con respuestas en el cuerpo: Spring utiliza Jackson para convertir la lista devuelta en JSON. En el ejemplo anterior no busca una plantilla llamada como el resultado. La interfaz, si existe, la construye el consumidor; Postman muestra los datos recibidos.

Esto no significa que cualquier método devuelva automáticamente todos los códigos apropiados. Para decidir el código, cabeceras y cuerpo podemos usar `ResponseEntity`. En este proyecto POST responde **201** con una cabecera `Location` que indica la URL del animal creado; DELETE responde **204** sin cuerpo. Ambos se pueden observar en Postman.

## 5. Recorrido por el código: del cliente a la base y vuelta

Sigue las peticiones de Postman abriendo estos archivos en orden. Primero repasaremos lo que se mantiene de persistencia y después nos detendremos en las piezas nuevas para HTTP y JSON.

### 5.1. Arranque y configuración

1. Abre [`pom.xml`](pom.xml): declara las dependencias de Spring MVC, JPA y validación, los conectores para MariaDB y MySQL y el dialecto comunitario para MariaDB 10.4. Las bibliotecas necesarias para JSON, incluida Jackson, llegan a través de las dependencias de Spring Boot; no se ha escrito una dependencia de Jackson por separado.
2. [`PrimeraApiApplication.java`](src/main/java/com/example/primerapi/PrimeraApiApplication.java) inicia la aplicación. Spring crea los componentes y pone en marcha el servidor web.
3. En [`application.properties`](src/main/resources/application.properties) están la conexión, el dialecto y `ddl-auto=update` que ya conoces de persistencia. También se indica cómo rechazar determinados datos JSON incorrectos, como se explica al final del recorrido.

### 5.2. GET: pedir la lista

**Postman → controlador → servicio → repositorio → base de datos → servicio → controlador → JSON → Postman**

1. Envía `GET /api/animales` y abre [`AnimalController.java`](src/main/java/com/example/primerapi/controller/AnimalController.java). `@RestController` indica que las respuestas van en el cuerpo HTTP; `@RequestMapping("/api/animales")` establece la ruta común. `@GetMapping` asocia el método `listar()` a la petición GET de esa ruta.
2. `listar()` llama a `service.listar()`. Abre [`AnimalService.java`](src/main/java/com/example/primerapi/service/AnimalService.java): el servicio solicita los animales ordenados por id. `@Transactional(readOnly = true)` delimita una transacción de lectura.
3. Abre [`AnimalRepository.java`](src/main/java/com/example/primerapi/repository/AnimalRepository.java). Al extender `JpaRepository`, dispone de `findAll` sin que escribamos SQL. JPA/Hibernate usa la conexión configurada para consultar la tabla.
4. Cada fila se representa mediante la entidad [`Animal.java`](src/main/java/com/example/primerapi/model/Animal.java). El servicio la transforma en [`AnimalRespuesta.java`](src/main/java/com/example/primerapi/dto/AnimalRespuesta.java) con `AnimalRespuesta.desde(...)`; la lista vuelve al controlador.
5. Spring encarga a Jackson convertir esa lista Java en JSON. Postman recibe un `200` y, por ejemplo, `[{"id":1,"nombre":"Luna","especie":"Perro","edad":3}]`.

### 5.3. ¿Por qué hay una entidad y dos DTO?

Un **DTO** (*Data Transfer Object*, objeto de transferencia de datos) agrupa los datos que entran o salen de una operación. Igual que en P5 separábamos los datos de la pantalla de la entidad, aquí separamos los datos de la API de la entidad JPA. Ambos DTO son `record`: una forma compacta de declarar clases cuyo objetivo principal es transportar datos.

| Archivo | Papel | Campos |
|---|---|---|
| [`Animal.java`](src/main/java/com/example/primerapi/model/Animal.java) | Entidad que JPA relaciona con la tabla `animales`. | `id`, `nombre`, `especie`, `edad` |
| [`AnimalPeticion.java`](src/main/java/com/example/primerapi/dto/AnimalPeticion.java) | Datos que el cliente puede enviar al crear o actualizar. | `nombre`, `especie`, `edad` |
| [`AnimalRespuesta.java`](src/main/java/com/example/primerapi/dto/AnimalRespuesta.java) | Datos que la API decide devolver. | `id`, `nombre`, `especie`, `edad` |

El cliente no decide el id al crear: lo genera la base de datos. Separar los tipos también permite modificar la entidad sin exponer automáticamente todos sus campos. No se está guardando el DTO en la base: el servicio crea o modifica una entidad.

### 5.4. POST: del JSON a un animal guardado

1. En Postman envía el JSON de creación. En [`AnimalController.java`](src/main/java/com/example/primerapi/controller/AnimalController.java) busca `crear`: `@PostMapping` recibe POST en la ruta común.
2. `@RequestBody` indica a Spring que lea el cuerpo de la petición. Jackson lo convierte en `AnimalPeticion`; después `@Valid` comprueba las restricciones declaradas en [`AnimalPeticion.java`](src/main/java/com/example/primerapi/dto/AnimalPeticion.java). Por ejemplo, `@NotBlank` rechaza un nombre vacío y `@Min` / `@Max` comprueban la edad. Si falla la conversión o la validación, no se ejecuta la creación en el servicio.
3. El controlador pasa la petición válida a `service.crear(...)`. En [`AnimalService.java`](src/main/java/com/example/primerapi/service/AnimalService.java), el servicio elimina espacios en los extremos con `strip()`, construye un `Animal` y llama a `repository.save(animal)`.
4. Hibernate inserta el animal en la tabla y obtiene su id. El servicio crea un `AnimalRespuesta`; el controlador usa `ResponseEntity.created(ubicacion).body(creado)` para responder `201`, incluir `Location` y devolver el objeto. Spring y Jackson escriben ese objeto como JSON.

La transacción del servicio termina antes de entregar la respuesta al cliente. `Location` contiene la dirección para consultar el animal que se acaba de crear.

### 5.5. GET por id, PUT y DELETE

- **GET por id:** `@GetMapping("/{id}")` identifica la operación y `@PathVariable` obtiene el texto de la ruta. El controlador comprueba que sea un id positivo válido y llama al servicio. `buscar` usa `findById`; si hay animal, se devuelve como `AnimalRespuesta`.
- **PUT:** `@PutMapping("/{id}")` recibe id y cuerpo. Tras convertir y validar el cuerpo, el servicio busca la entidad, sustituye los tres campos editables y la guarda. Devuelve los datos actualizados.
- **DELETE:** `@DeleteMapping("/{id}")` recibe el id; el servicio busca y elimina la entidad. `ResponseEntity.noContent().build()` genera la respuesta `204` sin cuerpo.

Los métodos del servicio que modifican datos usan `@Transactional`. El controlador se ocupa de la petición y la respuesta HTTP; el servicio coordina las operaciones sobre los datos.

### 5.6. ¿Qué ocurre si hay errores?

Abre [`GestorErrores.java`](src/main/java/com/example/primerapi/exception/GestorErrores.java). `@RestControllerAdvice` permite centralizar respuestas para excepciones de los controladores REST:

- Si `buscar` no encuentra un animal, lanza [`AnimalNoEncontradoException`](src/main/java/com/example/primerapi/exception/AnimalNoEncontradoException.java) y el gestor responde `404`.
- Si el id no es un entero positivo válido, el controlador lanza [`IdInvalidoException`](src/main/java/com/example/primerapi/exception/IdInvalidoException.java) y el gestor responde `400`.
- Si `@Valid` detecta campos incorrectos, el gestor responde `400` con los mensajes en `campos`. Si falta el cuerpo o Jackson no puede leerlo, responde `400` con un mensaje general.

`ErrorApi` es el `record` que agrupa fecha, estado, mensaje y campos; Jackson también lo transforma en JSON. Los errores HTTP y fallos internos no previstos en este gestor los resuelve Spring y pueden tener otra estructura.

Por último, [`ConfiguracionJson.java`](src/main/java/com/example/primerapi/config/ConfiguracionJson.java) configura Jackson para rechazar claves repetidas y conversiones automáticas de números o booleanos a texto. Las opciones de [`application.properties`](src/main/resources/application.properties) completan la lectura estricta: por ejemplo, no se acepta un campo desconocido ni un decimal para la edad entera. Así el cliente recibe un error en lugar de que se interpreten silenciosamente datos distintos de los esperados.

No hay paginación, relaciones ni autenticación: el listado carga todos los registros y esta API no debe exponerse directamente en producción. En un sistema real habría que añadir seguridad, una estrategia de evolución del esquema, paginación y pruebas, entre otras medidas.
