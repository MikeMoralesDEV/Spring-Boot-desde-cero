# Guía de recorrido — Pruebas de persistencia

## Para qué sirve este proyecto

En P3 ya se han visto pruebas con Mockito: se sustituye el repositorio por un objeto simulado para comprobar qué hace el servicio. Eso es útil para probar lógica de Java rápidamente, pero **no comprueba que Hibernate pueda crear el esquema, convertir una entidad a SQL ni recuperar lo guardado desde una base**.

Este proyecto se centra en esas comprobaciones reales. Spring Boot inicia una base H2 temporal para las pruebas, carga las entidades y los repositorios JPA, y cada prueba trabaja con esa base. No se conecta a MariaDB o MySQL ni modifica las bases de datos del equipo.

## Mapa para navegar por el proyecto

Recorre los archivos en este orden:

1. `proyecto/pom.xml`: mira las dependencias de JPA, H2 y pruebas. H2 se utiliza para las pruebas, y las bibliotecas de prueba proporcionan JUnit, aserciones y la integración de Spring.
2. `proyecto/src/main/resources/application.properties`: contiene la configuración para ejecutar la aplicación de ejemplo. En las pruebas, `@DataJpaTest` sustituye la conexión por una base H2 aislada.
3. `proyecto/src/main/java/com/example/pruebas/modelo/Libro.java`: entidad que Hibernate mapeará a la tabla `libro`.
4. `proyecto/src/main/java/com/example/pruebas/repositorio/LibroRepositorio.java`: interfaz Spring Data JPA para acceder a las entidades.
5. `proyecto/src/test/java/com/example/pruebas/repositorio/LibroRepositorioTests.java`: pruebas de persistencia con una base real H2.
6. `proyecto/src/test/java/com/example/pruebas/servicio/LibroServicioTests.java`: pruebas unitarias con el repositorio simulado; compáralas con las pruebas del repositorio.

La aplicación principal no hace nada más que permitir que Spring Boot descubra el modelo y configure JPA.

## Conceptos básicos de JUnit

- Una **prueba** es un método que prepara datos, ejecuta una acción y comprueba el resultado esperado.
- `@Test` indica a JUnit que debe ejecutar ese método como una prueba.
- Un nombre como `guardarLibro_asignaIdYPermiteRecuperarlo` describe el comportamiento que se verifica.
- Una **aserción** compara lo ocurrido con lo esperado. Por ejemplo, `assertEquals(1L, libro.getId())` comprueba que el identificador recuperado es uno.
- Si una aserción falla, JUnit marca esa prueba como fallida y muestra la diferencia. Si se produce una excepción inesperada, se marca como error.
- Las pruebas deben poder ejecutarse repetidamente y no depender del orden en que se ejecutan.

## Cómo leer una prueba de persistencia

Abre `LibroRepositorioTests.java`. Las anotaciones de la clase preparan el contexto de Spring para probar la capa JPA. No se crea un servidor web completo.

En la prueba de guardado y recuperación, sigue este recorrido:

1. Se construye un `Libro` Java con valores conocidos.
2. `libroRepositorio.save(...)` solicita a Spring Data JPA que lo guarde.
3. `flush()` fuerza a Hibernate a enviar las operaciones pendientes a H2 en ese momento. Sin él, algunos errores podrían aparecer solo al finalizar la transacción de prueba.
4. El repositorio busca el libro por su identificador.
5. Las aserciones comprueban que se generó un ID y que los valores leídos coinciden con los escritos.

Esta prueba recorre el mapeo completo: objeto Java, Hibernate, SQL, H2 y resultado de vuelta a un objeto Java. **No se ha simulado el repositorio.**

Otra prueba verifica restricciones de la tabla. El título se ha declarado único en la entidad; al intentar insertar dos libros con el mismo título y forzar el `flush`, la base rechaza el segundo. La prueba comprueba que se produce una excepción de integridad. Así se comprueba el esquema real, no solo una anotación aislada.

## ¿Por qué los datos no se acumulan entre pruebas?

`@DataJpaTest` ejecuta cada método dentro de una transacción de prueba y normalmente la revierte al terminar. Además, prepara una base H2 aislada para el contexto de la prueba. Por eso cada prueba empieza aislada y puede repetirse sin limpiar manualmente datos.

Durante la prueba se usa `flush()` para enviar SQL, pero al final el rollback deshace los cambios. La base configurada para las pruebas es temporal/en memoria, diferente de una base de desarrollo en archivo.

## Comparación con Mockito

En `LibroServicioTests.java`, Mockito sustituye el repositorio:

- se prepara un resultado simulado;
- se llama al servicio;
- se verifica que el servicio invocó al repositorio como se esperaba.

Esta prueba es rápida y adecuada para la lógica del servicio, pero no arranca Hibernate ni necesita una base. Si el mapeo de `Libro` estuviera mal, la prueba simulada podría pasar igualmente.

En cambio, `LibroRepositorioTests` utiliza el repositorio real y H2. Es más adecuada para comprobar que la persistencia funciona, aunque tarda más y configura más componentes.

En un proyecto se combinan ambos tipos según la pregunta:

| Pregunta | Tipo de prueba útil |
|---|---|
| ¿El servicio normaliza los datos y llama al repositorio? | Prueba unitaria con Mockito |
| ¿Hibernate guarda y recupera correctamente una entidad? | Prueba de persistencia con H2 |
| ¿Se muestra bien una ruta web y su plantilla? | Prueba MVC con MockMvc |

Una prueba no sustituye automáticamente a las otras: cada una comprueba una parte diferente.

## Ejecutar y leer el resultado

1. Abre una terminal en `p99-Ampliacion/Pruebas/proyecto`.
2. Ejecuta `.\mvnw.cmd test`.
3. Busca el resumen de Maven, con el total de pruebas, fallos y errores.
4. Si una prueba falla, localiza el método por su nombre y lee la primera aserción o excepción relevante del informe.

No ejecutes estas pruebas sobre la base de datos real de P3. La configuración de prueba usa H2 en memoria para que los datos sean aislados y desechables.

## Qué no cubre este ejemplo

Estas pruebas comprueban una entidad sencilla y el repositorio. No prueban el controlador, el HTML, MariaDB, las relaciones del refugio de P4 ni el comportamiento de cascadas. El objetivo es aprender a distinguir una prueba unitaria de una prueba que atraviesa realmente JPA y una base de datos.
