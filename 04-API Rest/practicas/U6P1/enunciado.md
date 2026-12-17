# U6P1 — De MVC a una API REST

## Objetivo y punto de partida

Transforma la aplicación [Biblioteca MVC](proyecto/README.md) en una API REST
para gestionar libros. Arranca primero el proyecto suministrado, ejecuta su
script SQL en una base **nueva y aislada** y comprueba el CRUD Thymeleaf.
Después, partiendo de ese código, implementa la API: puedes conservar las
vistas MVC o retirarlas. La API debe funcionar de forma independiente, sin
necesitar el proyecto P1 ni otro proyecto del repositorio. P1 es una referencia
didáctica, no una dependencia.

Trabaja con Spring Boot **4.1.1**, Java **23**, Maven, JPA y MariaDB o MySQL.
Usa Postman como consumidor. La aplicación no debe incluir seguridad para esta
práctica. El puerto inicial es `8086` y la configuración y el SQL están
explicados en el README del proyecto. Antes de importar, verifica el nombre de
la base y cambia el script y la URL si ya existe; nunca borres datos ajenos.

## Contrato de la API

La ruta base es `/api/libros`. Todos los cuerpos de entrada y salida indicados
son JSON. Separa la entidad JPA de los DTO de entrada y salida: el DTO de
entrada contiene `titulo` y `autor`; el de salida contiene además `id`.
Ambos textos son obligatorios, no pueden estar vacíos o contener solo
espacios y tienen un máximo de 100 caracteres. El identificador lo genera la
base de datos y no forma parte del DTO de entrada. No hace falta ordenar el
listado.

Ejemplo de entrada para POST y PUT:

```json
{"titulo":"La plaza del Diamante","autor":"Mercè Rodoreda"}
```

Ejemplo de respuesta individual (el identificador real puede ser otro):

```json
{"id":3,"titulo":"La plaza del Diamante","autor":"Mercè Rodoreda"}
```

| Método y ruta | Operación | Respuesta correcta |
|---|---|---|
| `GET /api/libros` | Listar todos los libros. | `200` y array JSON de DTO de salida; `[]` si no hay libros. |
| `GET /api/libros/{id}` | Consultar un libro. | `200` y DTO de salida. |
| `POST /api/libros` | Crear con el JSON de entrada. | `201` y DTO de salida con el identificador generado. |
| `PUT /api/libros/{id}` | Sustituir título y autor por los del JSON de entrada. | `200` y DTO de salida actualizado. |
| `DELETE /api/libros/{id}` | Eliminar el libro. | `204` sin cuerpo. |

Para un identificador numérico que no exista, GET individual, PUT y DELETE
responden `404`. Para un cuerpo JSON mal formado o con campos obligatorios
inválidos, POST y PUT responden `400`. Los errores incluyen un cuerpo JSON
con al menos un campo `mensaje` descriptivo; no se exige otro formato concreto.
Usa los códigos HTTP indicados y comprueba que las operaciones modifican la
base configurada. No se piden relaciones, paginación, autenticación, JWT,
Swagger ni pruebas automatizadas.

## Preguntas

Responde con tus palabras en el PDF de entrega, utilizando ejemplos de tu API:

1. **RA7 a)** ¿Qué es un servicio web y qué características tiene? Diferencia
   una respuesta HTML del MVC inicial de la respuesta JSON de tu API e indica
   en qué ámbitos o situaciones podría utilizarse.
2. **RA7 b)** ¿Qué ventajas ofrece publicar esta funcionalidad como servicio
   web para clientes diferentes? Indica también una limitación o coste.
3. **RA7 c)** ¿Qué papel cumplen Postman, HTTP y JSON al consumir tu servicio?
   Identifica método, URL, código y formato de un intercambio real; explica por
   qué JSON no es un protocolo de transporte.

## Entrega y comprobación

Entrega el **proyecto Maven completo** con wrapper, código, configuración y
script SQL, sin credenciales reales, junto con un **único PDF** que incluya:

- Una captura de Postman por cada una de las cinco operaciones anteriores, con
  método, URL, cuerpo cuando corresponda, estado y respuesta visibles. Usa el
  identificador generado por POST en las peticiones posteriores.
- Capturas adicionales de un `404` y un `400`, mostrando petición y respuesta.
- Las respuestas a las tres preguntas.

Añade al proyecto un `README.md` mínimo con requisitos, creación de la base
aislada a partir del SQL, variables de conexión, puerto, arranque y listado de
endpoints con un ejemplo de cuerpo y de error. Explica cómo repetir las
comprobaciones con Postman. No incluyas contraseñas reales.

## Evaluación criterial — RA7

Cada criterio se califica de forma independiente de 0 a 10 a partir de las
evidencias solicitadas; no se exigen entregables adicionales.

| Criterio | Evidencias de esta práctica |
|---|---|
| **a)** Se han reconocido las características propias y el ámbito de aplicación de los servicios web. | Respuesta a la pregunta 1: características, ámbito y comparación MVC/JSON. |
| **b)** Se han reconocido las ventajas de utilizar servicios web para proporcionar acceso a funcionalidades incorporadas a la lógica de negocio de una aplicación. | Respuesta a la pregunta 2: reutilización por distintos clientes y una limitación o coste. |
| **c)** Se han identificado las tecnologías y los protocolos implicados en el consumo de servicios web. | Respuesta a la pregunta 3: función de Postman, HTTP y JSON y ejemplo de intercambio. |
| **d)** Se han utilizado los estándares y arquitecturas más difundidos e implicados en el desarrollo de servicios web. | Rutas de recursos y operaciones HTTP que intercambian JSON, observables en el código y en las peticiones. |
| **e)** Se ha programado un servicio web. | Proyecto con API REST, CRUD, persistencia, DTO y tratamiento de errores. |
| **f)** Se ha verificado el funcionamiento del servicio web. | Capturas de las cinco operaciones y de los casos `400` y `404`, con petición y respuesta observables. |
| **g)** Se ha consumido el servicio web. | Peticiones manuales desde Postman a las cinco operaciones y respuestas obtenidas. |
| **h)** Se ha documentado un servicio web. | README con arranque, base, configuración, endpoints, ejemplos y pasos para comprobarlos. |
