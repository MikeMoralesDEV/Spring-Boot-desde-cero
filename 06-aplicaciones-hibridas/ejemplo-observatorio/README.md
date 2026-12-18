# Ejemplo: observatorio de proyectos

Aplicación docente de **Spring Boot, Spring MVC, Thymeleaf, JPA y MariaDB** que combina información pública de la API REST de GitHub con un repositorio relacional propio. Presenta indicadores por lenguaje mediante una gráfica Chart.js y una tabla HTML.

## Qué demuestra

1. **Reutilización de información:** al pulsar el botón, la aplicación consulta metadatos públicos de una lista de repositorios de GitHub. La fuente es una API HTTP/JSON de terceros.
2. **Procesamiento y repositorio específico:** Jackson convierte JSON en un DTO de entrada. La aplicación selecciona campos y los adapta a su entidad local `ProyectoObservado`, que JPA guarda en MariaDB. No persiste la respuesta externa completa ni depende de que GitHub esté disponible para cada visita.
3. **Reutilización de código:** Spring `RestClient`, Jackson, Spring Data JPA, Thymeleaf y Chart.js aportan funciones existentes. Chart.js dibuja los indicadores y la vista mantiene una tabla accesible si el CDN no está disponible.
4. **Análisis e inteligencia de negocio:** se agrupan los registros guardados por lenguaje y se calculan número de proyectos, estrellas y forks acumulados. La gráfica ayuda a comparar esos indicadores.
5. **Prueba y documentación:** las pruebas unitarias verifican la adaptación y agregación con dobles de prueba; este README describe las fuentes, el recorrido de datos y la ejecución.

La aplicación es híbrida porque combina una fuente externa, un almacén relacional propio y librerías de terceros en una aplicación web. **No es una aplicación móvil híbrida**, ni un sistema de Big Data. Los datos son una pequeña muestra de repositorios; no se debe presentar el cálculo en memoria como procesamiento de millones de filas. El ejemplo cubre una introducción al análisis/visualización de indicadores, no sustituye una plataforma como Spark o Power BI cuando estas sean exigidas explícitamente.

## Requisitos

- JDK 23.
- MariaDB (la guía usa XAMPP con MariaDB 10.4) o MySQL.
- Conexión a Internet para sincronizar con GitHub y cargar Chart.js desde CDN.
- Maven no necesita instalación si se usa el wrapper incluido.

El repositorio no incluye credenciales ni necesita token de GitHub. La API pública tiene límites de uso por dirección IP; sincronizar repetidamente puede hacer que GitHub rechace temporalmente peticiones. La página puede seguir mostrando lo que ya se guardó localmente.

## Preparar y arrancar en Windows

1. Inicia MariaDB y crea una base nueva y exclusiva para esta práctica:

   ```sql
   CREATE DATABASE observatorio_hibrido
     CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
   ```

   No configures la aplicación con una base importante o ajena. Hibernate usa `ddl-auto=update` para crear o actualizar tablas de prácticas; no es una herramienta de migraciones.

2. Desde esta carpeta, en PowerShell:

   ```powershell
   .\mvnw.cmd test
   .\mvnw.cmd spring-boot:run
   ```

3. Abre `http://localhost:8080`. Pulsa **Actualizar datos desde GitHub** y espera la redirección. Al completarse la carga aparecerán los proyectos, la tabla agregada y la gráfica.

El wrapper puede necesitar descargar Maven y dependencias la primera vez. La base predeterminada es `observatorio_hibrido`, con `root` sin contraseña **solo para XAMPP local**. Si tu configuración es distinta, define variables en la misma ventana PowerShell antes de arrancar:

```powershell
$env:DB_URL='jdbc:mariadb://localhost:3306/otra_base_vacia'
$env:DB_USERNAME='tu_usuario'
$env:DB_PASSWORD='tu_contraseña'
.\mvnw.cmd spring-boot:run
```

Para MySQL, apunta a una base vacía y cambia también el dialecto:

```powershell
$env:DB_URL='jdbc:mysql://localhost:3306/observatorio_hibrido'
$env:DB_USERNAME='tu_usuario'
$env:DB_PASSWORD='tu_contraseña'
$env:DB_DIALECT='org.hibernate.dialect.MySQLDialect'
.\mvnw.cmd spring-boot:run
```

## Recorrido del dato

1. El formulario Thymeleaf envía `POST /sincronizar`; el patrón Post/Redirect/Get evita repetir el POST al recargar.
2. `ServicioObservatorio` pide los datos a `ClienteGitHub`. El cliente hace `GET /repos/{propietario}/{nombre}` a la API pública usando `RestClient`.
3. GitHub responde JSON. Jackson convierte los campos elegidos a `GitHubRepositorioRespuesta`; `spring.jackson.property-naming-strategy=SNAKE_CASE` relaciona nombres como `stargazers_count` con componentes Java `stargazersCount`.
4. El servicio mapea cada DTO externo a `ProyectoObservado`. Si ya existe el nombre completo, actualiza la fila; en caso contrario crea una. Las peticiones externas se completan antes de guardar, evitando mantener una transacción SQL abierta durante la espera de red.
5. Spring Data JPA persiste la selección local en `proyectos_observados`. Al volver a visitar la página, los datos se leen de MariaDB, no de GitHub.
6. El servicio agrupa los registros locales por lenguaje y calcula métricas. El controlador las añade al `Model`; Thymeleaf genera la página HTML.
7. Chart.js recibe las listas serializadas por Thymeleaf y dibuja las estrellas por lenguaje. La tabla conserva los números y funciona como alternativa si el CDN no carga.

## Fuentes, reutilización y límites

| Elemento | Uso en el ejemplo |
|---|---|
| API REST de GitHub | Fuente externa de metadatos públicos JSON. No se envían credenciales ni se modifican repositorios. |
| MariaDB/MySQL | Repositorio local con una estructura elegida para las necesidades del dashboard. |
| Spring `RestClient` | Reutiliza un cliente HTTP ya implementado para comunicarse con el servicio externo. |
| Jackson | Reutiliza la conversión JSON ↔ objetos Java. |
| Spring Data JPA | Reutiliza la persistencia ORM para consultar y guardar el modelo local. |
| Thymeleaf | Genera HTML en el servidor con los datos persistidos y procesados. |
| Chart.js 4.4.7 | Librería de terceros para visualizar un indicador agregado en el navegador. Se carga desde CDN. |

El tablero realiza análisis descriptivo básico, útil como introducción a inteligencia de negocio: cantidades y sumas agrupadas. No se cargan grandes volúmenes, no se entrena un modelo y no se emplea una plataforma de Big Data. Para un volumen elevado, el procesamiento y la arquitectura tendrían que cambiar (por ejemplo, agregaciones en la base o una plataforma especializada).

La lista consultada está en `src/main/resources/application.properties` (`app.github.repositories`). Cada valor tiene formato `propietario/nombre`. La llamada solo usa esa lista fija; el visitante no proporciona una URL, por lo que la aplicación no funciona como proxy abierto. La API pública de GitHub puede cambiar, fallar o limitar peticiones. Si una llamada falla, se registra el error y la página informa del problema sin guardar una importación incompleta.

Los datos públicos pueden cambiar entre sincronizaciones. Las filas locales son una **copia de trabajo** para este ejercicio; no equivalen a una copia oficial ni garantizan actualización instantánea. Revisa las condiciones y atribución de la fuente si reutilizas los datos fuera de la práctica.

## Código y pruebas

- `configuracion/ClienteGitHubConfig.java`: crea el cliente HTTP compartido.
- `cliente/ClienteGitHub.java`: construye llamadas a la API y convierte sus respuestas.
- `cliente/GitHubRepositorioRespuesta.java`: DTO externo; no es entidad JPA.
- `modelo/ProyectoObservado.java`: modelo local específico y mapeo de datos externos.
- `repositorio/ProyectoObservadoRepositorio.java`: interfaz Spring Data para MariaDB.
- `servicio/ServicioObservatorio.java`: sincronización y cálculo de indicadores.
- `controlador/ObservatorioControlador.java`: interacción MVC, mensajes de error y modelo para Thymeleaf.
- `templates/observatorio.html`: vista y gráfico Chart.js.
- `ServicioObservatorioTests.java`: pruebas sin GitHub ni conexión a MariaDB.

Ejecuta `.\mvnw.cmd test` para verificar el cálculo por lenguaje y el mapeo de la importación. Las pruebas sustituyen los colaboradores externos con Mockito; no demuestran por sí solas que GitHub o MariaDB estén disponibles. La integración completa se comprueba ejecutando la aplicación, sincronizando y observando los datos persistidos.

## Evidencias respecto al RA de aplicaciones híbridas

| Criterio | Evidencia observable |
|---|---|
| **a)** Reutilización de código e información | Fuente GitHub, librerías utilizadas y razones descritas en este README y en el recorrido del dato. |
| **b)** Tecnologías aplicables | Spring MVC, Thymeleaf, JPA, HTTP/JSON, MariaDB y Chart.js identificados en el código y `pom.xml`. |
| **c)** Recuperar y procesar repositorios existentes | `ClienteGitHub` recupera metadatos públicos; `ServicioObservatorio` los adapta y agrupa. |
| **d)** Crear repositorios específicos | `ProyectoObservado` y la tabla `proyectos_observados` guardan solo la información que necesita esta aplicación. |
| **e)** Incorporar funcionalidades con librerías/frameworks | Spring realiza HTTP, mapeo y persistencia; Chart.js presenta indicadores. |
| **f)** Construir sobre información y código de terceros | El dashboard reutiliza la API de GitHub y bibliotecas existentes, sin copiar sus implementaciones. |
| **g)** Análisis/BI | Agregación por lenguaje, suma de estrellas/forks, tabla y gráfica. La práctica es BI introductoria; explícitamente no es procesamiento Big Data. |
| **h)** Pruebas, depuración y documentación | Tests unitarios, manejo visible de fallos de GitHub, recorrido del código e instrucciones reproducibles. |
