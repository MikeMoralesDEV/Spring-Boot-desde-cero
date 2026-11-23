# Puesta en producción de una aplicación Spring Boot

## Contexto laboral

En un equipo de desarrollo, una aplicación no se ejecuta en el ordenador del programador para siempre. Una vez revisada, el equipo genera una versión empaquetada y la entrega al entorno donde se utilizará: por ejemplo, un servidor virtual de la empresa o un contenedor gestionado por el equipo de sistemas.

El equipo de desarrollo suele preparar y verificar el artefacto. La persona responsable del despliegue configura el entorno, conecta la aplicación con los servicios necesarios y comprueba que la nueva versión está funcionando.

## Del proyecto al artefacto ejecutable

Los proyectos Spring Boot de este repositorio utilizan Maven. Desde la carpeta del proyecto se puede crear el paquete con:

```powershell
.\mvnw.cmd clean package
```

Maven compila el código, ejecuta las pruebas configuradas y genera un archivo JAR dentro de `target`. Si las pruebas fallan, la generación se detiene, salvo que se haya configurado expresamente otra cosa.

El plugin de Spring Boot prepara un JAR ejecutable que incluye la aplicación y sus dependencias. Se puede iniciar así:

```powershell
java -jar target\nombre-del-proyecto-version.jar
```

En el servidor también debe estar disponible una versión compatible del entorno Java. El JAR incluye las bibliotecas de la aplicación, pero **no incluye Java, el servidor de base de datos ni la propia base de datos**.

## Configuración por entorno

El mismo artefacto puede desplegarse en distintos entornos —pruebas, preproducción y producción— sin recompilarlo. Lo que cambia es su configuración: dirección de la base de datos, credenciales, puerto, nivel de registro u otros valores externos.

En Spring Boot pueden definirse valores distintos para un perfil, por ejemplo `application-prod.properties`, y activarlo con `SPRING_PROFILES_ACTIVE=prod`. También es habitual sobrescribir propiedades mediante variables de entorno. En P3 se usan `DB_URL`, `DB_USERNAME` y `DB_PASSWORD` para configurar la conexión.

Las credenciales reales no deben guardarse en el repositorio ni incluirse dentro del JAR. En un entorno laboral se proporcionan al servicio mediante la configuración protegida del servidor o de la plataforma de despliegue.

## La base de datos en producción

La aplicación necesita que la base de datos esté disponible y que el usuario configurado tenga solo los permisos necesarios. El despliegue debe tener en cuenta el esquema y los datos existentes; no debe apuntar una configuración de aprendizaje con `ddl-auto=create` a una base real.

Para una aplicación en producción, los cambios de esquema se gestionan de forma explícita con migraciones revisadas y probadas. Hibernate puede configurarse para validar el esquema, en vez de modificarlo automáticamente. Consulta [Evolución del esquema](Evolucion-esquema.md) para entender esa responsabilidad.

## Arranque y comprobación

Después de configurar el entorno, se inicia el JAR como un proceso o servicio administrado por el sistema o la plataforma. En un despliegue real, se comprueba al menos que:

- la aplicación arranca con la configuración del entorno;
- puede conectarse a sus servicios, especialmente a la base de datos;
- responde por la dirección y el puerto esperados;
- los registros de ejecución no muestran errores de configuración o conexión.

En producción, la aplicación suele permanecer en ejecución y el sistema se encarga de iniciarla, detenerla y reiniciarla. No se recomienda depender de una consola interactiva abierta por una persona.

## Qué significa —y qué no significa— estar listo para producción

Generar un JAR ejecutable es **empaquetar** la aplicación para distribuirla y ejecutarla; no garantiza por sí solo que sea adecuada para producción. El ejemplo P3 es didáctico: antes de publicar una aplicación real también se deben revisar seguridad, permisos, gestión de credenciales, copias de seguridad, migraciones, monitorización y requisitos de disponibilidad de la organización.

El JAR permite entregar una versión concreta del software. La configuración externa permite adaptarla a cada entorno. La preparación del despliegue y la protección de los datos completan el trabajo necesario para utilizarla de forma responsable.
