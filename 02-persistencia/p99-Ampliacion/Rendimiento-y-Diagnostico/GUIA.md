# Rendimiento y diagnóstico de aplicaciones con persistencia

## 1. ¿Por qué estudiar esto?

Una aplicación puede funcionar correctamente con pocos datos y volverse lenta cuando aumentan los registros o el número de usuarios. A veces el problema está en una consulta que tarda; otras, la aplicación hace muchas consultas pequeñas, recupera más datos de los necesarios, espera por la red o realiza trabajo repetido en Java.

En un equipo de desarrollo no se debería afirmar «la base de datos es lenta» sin comprobarlo. Primero hay que observar el comportamiento, reunir datos y acotar dónde se consume el tiempo. Después se propone un cambio y se mide si realmente mejora.

Esta guía presenta métodos de diagnóstico y ejemplos orientativos. No es una lista de optimizaciones que haya que aplicar siempre: una mejora útil en un caso puede ser innecesaria o perjudicial en otro.

## 2. Ideas básicas para hablar de rendimiento

### Tiempo de respuesta

Es el tiempo que transcurre desde que se inicia una acción hasta que se obtiene su respuesta. En una aplicación web puede incluir:

1. El navegador enviando la petición.
2. Spring MVC procesando la ruta y los parámetros.
3. El controlador y el servicio ejecutando lógica Java.
4. Hibernate preparando y ejecutando consultas SQL.
5. La base de datos procesando esas consultas y devolviendo resultados.
6. La aplicación generando la respuesta, por ejemplo, con Thymeleaf.
7. El servidor enviando la respuesta al navegador.

El tiempo total no es necesariamente tiempo de base de datos. Una consulta que tarda pocos milisegundos no explica por sí sola una respuesta lenta si el problema está en otra parte.

### Número de consultas

Una petición puede ejecutar una consulta o muchas. Aunque cada consulta sea rápida, un número elevado puede acumular latencia, especialmente si cada una necesita comunicación con el servidor de base de datos.

### Volumen de datos

Hay que considerar tanto cuántas filas se leen como cuántas columnas y asociaciones se cargan. Recuperar miles de filas para mostrar diez elementos puede ser un problema aunque la consulta individual sea rápida.

### Rendimiento no es solo velocidad

Una aplicación debe seguir siendo correcta, legible y mantenible. Una optimización que acelera una pantalla pero muestra datos incompletos, rompe la seguridad o complica innecesariamente el código no es una mejora válida.

## 3. Un método de diagnóstico

Sigue este orden cuando una operación parezca lenta:

1. **Describe el síntoma.** ¿Qué pantalla o acción es lenta? ¿Ocurre siempre o solo con muchos datos?
2. **Reproduce el caso.** Usa los mismos pasos y anota el volumen de datos y el entorno.
3. **Mide antes de cambiar.** Registra el tiempo de respuesta y cuántas consultas se ejecutan.
4. **Localiza la parte costosa.** Determina si el tiempo se consume en la aplicación, la base de datos o la comunicación entre ambas.
5. **Formula una hipótesis concreta.** Por ejemplo: «se ejecuta una consulta por cada fila del listado».
6. **Prueba un cambio pequeño.** Cambia una causa cada vez para saber qué produjo el resultado.
7. **Mide de nuevo en condiciones comparables.** Comprueba rendimiento y funcionalidad.
8. **Conserva el cambio solo si hay evidencia de mejora y el código sigue siendo correcto.**

Evita medir una vez y concluir. El primer acceso puede incluir inicialización, conexión o cachés vacías. Repite las mediciones y compara condiciones equivalentes.

## 4. Observar el SQL generado por Hibernate

Hibernate traduce las operaciones JPA en SQL. Observar ese SQL ayuda a entender qué trabajo está haciendo realmente la aplicación.

En los proyectos de aprendizaje se puede activar:

```properties
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true
```

La primera propiedad muestra consultas SQL; la segunda las presenta con formato más legible. En una prueba local sirven para aprender y depurar.

### Qué mirar

- ¿Se ejecuta un `SELECT` o muchos?
- ¿La misma consulta se repite varias veces?
- ¿Se seleccionan columnas de más?
- ¿Se ejecuta una consulta al abrir una página y otra por cada elemento del listado?
- ¿La aplicación envía `INSERT`, `UPDATE` o `DELETE` cuando esperabas solo una lectura?
- ¿El SQL incluye las condiciones y el orden esperados?

El SQL mostrado normalmente usa marcadores `?` para los valores. Esto es normal: el driver envía la consulta y sus parámetros por separado.

### Usar logs en vez de imprimir sin control

`show-sql` es cómodo para empezar, pero genera salida directamente y puede ser demasiado ruidoso. En un proyecto que necesite más control se pueden configurar categorías de logging para Hibernate y JDBC en el entorno local.

Los logs detallados pueden revelar valores de datos y producir mucho volumen. No deben activarse indiscriminadamente en producción; se ajustan al propósito del diagnóstico y a las políticas del equipo.

## 5. El problema N+1

### Qué significa

Supón que una página muestra diez animales y, para cada animal, también presenta el nombre de su especie. La aplicación recupera primero la lista de animales con una consulta. Después, al acceder a la especie de cada animal, Hibernate puede ejecutar una consulta adicional por animal:

- 1 consulta para cargar los animales.
- 10 consultas para cargar las especies.
- Total: 11 consultas para una sola página.

Ese patrón se conoce como **N+1**. El primer número representa la consulta inicial; el segundo, las consultas repetidas relacionadas con cada resultado.

Con pocos registros quizá no se note. Con cientos de filas puede producir muchas consultas y aumentar el tiempo de respuesta.

### Cómo detectarlo

1. Activa temporalmente la salida SQL en una ejecución local.
2. Abre la ruta que muestra la lista.
3. Cuenta las consultas ejecutadas y fíjate si una consulta similar aparece repetida.
4. Repite la comprobación con más registros.

No basta con ver que hay varias consultas: algunas operaciones necesitan más de una. Hay que comprobar si el número crece aproximadamente con cada fila y si esa repetición es evitable.

### Posibles soluciones

Según el caso, se puede:

- Recuperar explícitamente la asociación necesaria mediante una consulta con `JOIN FETCH`.
- Crear una consulta que proyecte solo los datos que la pantalla necesita.
- Usar una proyección DTO para devolver directamente esos datos.
- Cambiar la forma de construir la vista para no recorrer asociaciones innecesarias.

No cambies todas las relaciones a carga inmediata para «arreglar N+1». Eso puede cargar datos que no se necesitan, generar consultas grandes o traer muchas relaciones a la vez. La solución debe responder a la consulta concreta de la pantalla.

## 6. Carga diferida y carga inmediata

Las relaciones ORM pueden cargarse junto con la entidad o cuando se accede a ellas:

- **Inmediata (`EAGER`)**: se solicita cargar la relación como parte de la recuperación de la entidad. No significa necesariamente que siempre haya un único SQL; Hibernate puede resolverlo de distintas formas.
- **Diferida (`LAZY`)**: se deja para cuando el programa accede a la relación, mientras exista un contexto de persistencia capaz de cargarla.

La carga diferida evita traer automáticamente asociaciones que quizá no se usen, pero si se accede a ellas dentro de un bucle puede provocar N+1. La inmediata puede evitar ciertos accesos posteriores, pero puede recuperar datos innecesarios.

Por eso la decisión no es «LAZY siempre» ni «EAGER siempre». Piensa qué datos requiere cada caso de uso y observa las consultas que genera. Las estrategias por defecto de JPA varían según el tipo de relación, así que conviene declararlas y usarlas entendiendo su efecto.

### Acceso fuera del contexto de persistencia

Una asociación diferida puede necesitar una consulta al acceder a ella. Si el contexto de persistencia ya se cerró, Hibernate no puede cargarla y puede producir un error de inicialización diferida.

Una solución habitual es que el servicio recupere, dentro de su operación, los datos necesarios y devuelva una estructura adecuada a la vista. No se debe depender de que una plantilla acceda de forma accidental a cualquier relación.

## 7. Recuperar solo lo necesario

Un `findAll()` puede ser cómodo para empezar, pero devuelve todos los registros. A medida que crecen los datos:

- una pantalla puede tardar más;
- aumenta el uso de memoria;
- la respuesta HTML se hace más grande;
- el usuario tiene que recorrer muchos resultados.

Opciones habituales:

- **Paginación:** recuperar un bloque de resultados por página.
- **Ordenación:** presentar los datos en un orden útil.
- **Filtros en la base de datos:** solicitar solo las filas que cumplen los criterios.
- **Proyecciones:** recuperar únicamente los campos necesarios para una vista.

Estas opciones reducen datos transferidos y procesados. No sustituyas automáticamente un filtro de base de datos por filtrar una lista completa en Java: eso solo es razonable cuando el conjunto ya es pequeño y está cargado por una razón válida.

## 8. Índices: aceleran algunas consultas, con un coste

Un índice es una estructura que ayuda a la base de datos a localizar filas por determinadas columnas. Puede mejorar filtros, uniones y ordenaciones si coincide con las consultas frecuentes.

Pero los índices también:

- ocupan espacio;
- deben actualizarse cuando se insertan, modifican o eliminan filas;
- pueden ralentizar escrituras si hay demasiados;
- no garantizan que cualquier consulta sea rápida.

No se deben crear índices en todas las columnas por costumbre. Se identifican consultas importantes, se revisa el plan de ejecución y se añaden índices justificados por el uso real.

Las claves primarias y restricciones únicas suelen crear índices como parte del diseño del esquema. Eso no significa que todas las columnas de una tabla necesiten uno.

## 9. Plan de ejecución

Las bases de datos pueden explicar cómo planean ejecutar una consulta. En SQL suele utilizarse `EXPLAIN` y, dependiendo del motor, una variante como `EXPLAIN ANALYZE` puede mostrar también información de una ejecución real.

El plan puede ayudar a averiguar:

- si la base recorre toda la tabla;
- si utiliza un índice;
- cómo combina tablas;
- qué parte estima como más costosa.

El plan depende del motor y de la distribución de los datos. El comportamiento de H2 no representa necesariamente el de MariaDB o MySQL. Para diagnosticar un problema de producción hay que reproducirlo, cuando sea posible, con el mismo motor y datos de volumen comparable.

Ejecuta planes de análisis solo en entornos controlados: algunas variantes ejecutan de verdad la consulta.

## 10. Cómo medir con criterio

### Define qué vas a comparar

Antes de optimizar, define una medida:

- tiempo de una operación;
- número de consultas;
- cantidad de filas recuperadas;
- tamaño de respuesta;
- uso de memoria;
- tiempo de una consulta concreta.

No intentes optimizar todas a la vez.

### Mantén condiciones comparables

Compara la misma operación con volumen parecido, misma configuración y entorno. Anota si la medición fue la primera o una repetición. Evita comparar el portátil local con un servidor distinto y atribuir toda diferencia al código.

### Comprueba la corrección

Una versión más rápida no sirve si omite resultados, altera el orden esperado o muestra datos de otra persona. Después de cada cambio, verifica que el comportamiento funcional sigue siendo correcto.

## 11. Diagnóstico de problemas comunes

### La página tarda y no sabes por qué

- Mide por separado el tiempo de respuesta y el tiempo de consultas.
- Revisa si la vista accede a relaciones.
- Cuenta las consultas SQL.
- Comprueba si hay llamadas externas o trabajo pesado en Java.

### Hay muchas consultas repetidas

- Busca un patrón N+1.
- Localiza qué relación se inicializa repetidamente.
- Decide qué datos necesita la pantalla y prueba una consulta específica.

### Una consulta tarda aunque se ejecuta una sola vez

- Comprueba cuántas filas y columnas devuelve.
- Revisa filtros, ordenación y uniones.
- Observa su plan de ejecución con el motor empleado.
- Considera un índice solo si el patrón de consulta y el plan lo justifican.

### La aplicación usa mucha memoria

- Comprueba si carga tablas completas.
- Evalúa paginación o recuperación por partes.
- Revisa si se acumulan entidades en el contexto de persistencia durante una operación grande.

### Un cambio no mejora nada

Puede que la causa estuviera en otra parte, que el volumen de prueba fuera demasiado pequeño o que la medición fuera ruidosa. Revierte o reconsidera el cambio y vuelve a medir; no mantengas complejidad solo porque se esperaba que ayudara.

## 12. Buenas prácticas para el equipo

- No registres contraseñas, tokens ni datos personales innecesarios en logs.
- Evita dejar SQL detallado activado en producción sin una razón y control de acceso a los registros.
- No copies datos sensibles de producción a equipos personales para reproducir un problema.
- Anonimiza datos de prueba cuando sea posible.
- Documenta el síntoma, la medición inicial, la causa encontrada y el efecto del cambio.
- Distingue las estimaciones del plan de ejecución de los tiempos observados.

## 13. Resumen

1. Una respuesta lenta no implica automáticamente que la base de datos sea la causa.
2. Observa el SQL y cuenta consultas antes de optimizar.
3. N+1 es un ejemplo frecuente de muchas consultas disparadas al recorrer relaciones.
4. `LAZY`, `EAGER`, `JOIN FETCH`, proyecciones, paginación e índices son herramientas con ventajas y costes.
5. H2 sirve para aprender, pero no sustituye pruebas de rendimiento en el motor de producción.
6. Cambia una cosa cada vez, vuelve a medir y comprueba que la aplicación conserva su comportamiento correcto.

## Glosario breve

| Término | Significado |
|---|---|
| Latencia | Tiempo que tarda una operación en obtener respuesta. |
| SQL generado | Consulta o instrucción que Hibernate envía a la base de datos. |
| N+1 | Una consulta inicial seguida de consultas adicionales repetidas por cada resultado. |
| Carga diferida | Recuperar una relación cuando se accede a ella, no necesariamente al cargar la entidad principal. |
| Proyección | Resultado que contiene solo los datos necesarios, en vez de la entidad completa. |
| Paginación | Dividir el conjunto de resultados en bloques manejables. |
| Índice | Estructura que puede ayudar a localizar filas más rápido y que también tiene costes de espacio y escritura. |
| Plan de ejecución | Descripción de cómo la base de datos pretende ejecutar una consulta. |
