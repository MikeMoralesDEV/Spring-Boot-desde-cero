# P4 · Cómo escribir el README de una API

[Antes de programar](1-antes-de-programar.md) · [OpenAPI](2-openapi-swagger.md) · [P2 real](../p2-api-relacional/README.md) · [P3 real](../p3-api-seguridad/README.md)

El **README** es la puerta de entrada del repositorio: ayuda a otra persona a entender, instalar, arrancar, consumir y mantener el proyecto. No reemplaza el contrato detallado de cada endpoint: enlázalo. Escribe instrucciones que puedan repetirse desde una copia nueva, con requisitos y rutas reales. La plantilla siguiente es una guía para adaptar, no una descripción automática de cualquier API.

## 1. Orden recomendado

1. **Propósito y alcance:** qué problema resuelve, recursos y límites; versión o estado del proyecto.
2. **Requisitos:** versiones de JDK, base de datos, herramienta cliente y puertos; indica si hay wrapper Maven.
3. **Base de datos y configuración:** cómo crear una base aislada, quién crea tablas, variables necesarias, valores de ejemplo y advertencias sobre datos y migraciones.
4. **Ejecución:** directorio de trabajo, comando de arranque, URL, cómo parar y cómo detectar fallos frecuentes.
5. **Uso y seguridad:** autenticación, permisos y CSRF si existen; si no existen, dilo explícitamente y advierte del riesgo.
6. **Contrato y ejemplos:** enlace real a OpenAPI/documentación, método, URL, cabeceras, cuerpo, respuesta y errores. Explica paginación y límites.
7. **Comprobación y mantenimiento:** pasos manuales repetibles, cambios de contrato y restricciones conocidas.

## 2. Plantilla comentada, adaptada a P2

Los textos entre corchetes son indicaciones para sustituir; no los copies como si fueran instrucciones terminadas. Este ejemplo de ejecución es para **Windows PowerShell y MariaDB 10.4 local**; consulta [P2](../p2-api-relacional/README.md) para alternativas y detalles.

````markdown
# API de especies y animales

Permite gestionar especies y animales. Cada animal pertenece a una especie
existente. Proyecto local de aprendizaje; no preparado para Internet.

## Requisitos

- JDK 23 o superior: comprueba `java -version` y `JAVA_HOME`.
- MariaDB 10.4 de XAMPP en localhost:3306, Postman y el wrapper Maven incluido.

## Base de datos y configuración

Crea una base aislada para la práctica, después de comprobar que no existe:

```sql
CREATE DATABASE p2_api_relacional CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

Arranca MariaDB antes de la aplicación. Hibernate con `ddl-auto=update` crea
o modifica tablas; no es una migración de producción. No apuntes a bases
importantes. La configuración predeterminada es para XAMPP local. Para otra
cuenta, configura `DB_URL`, `DB_USERNAME` y `DB_PASSWORD` como variables de
entorno en la ventana de ejecución; no guardes contraseñas reales en Git.
La URL y el dialecto dependen del servidor: consulta la guía completa de P2.

## Arranque

Desde `04-API Rest\p2-api-relacional` en PowerShell:

```powershell
.\mvnw.cmd spring-boot:run
```

Espera al arranque y usa `http://localhost:8080`. Para detener, Ctrl+C.
Si falla, comprueba JDK, servidor, base, credenciales, dialecto y puertos.

## Seguridad

P2 no tiene autenticación, roles ni CSRF: quien acceda puede escribir.
Úsala solo en local. P3 es otro proyecto con sesión, roles y CSRF.

## Contrato y petición de ejemplo

[Sustituye este texto por un enlace relativo que exista a la documentación
de endpoints o especificación OpenAPI del proyecto.]

En Postman, `POST http://localhost:8080/api/especies`, Body → raw → JSON,
con `Content-Type: application/json`:

```json
{"nombre":"Perro"}
```

Respuesta posible 201, cabecera `Location: http://localhost:8080/api/especies/1`:

```json
{"id":1,"nombre":"Perro"}
```

El id real puede ser otro. `GET /api/especies/1` devuelve 200 si existe;
usa el id recibido. Las colecciones son paginadas.

## Límites y errores

Nombre obligatorio no blanco, máximo 80 caracteres; edad entera 0–100;
especie existente. Validación o JSON inválido: 400; recurso inexistente:
404; borrar una especie con animales: 409. DELETE correcto devuelve 204
sin cuerpo. [Añade enlace a filtros, paginación y esquema de errores real.]

## Comprobación

[Describe pasos reproducibles con datos propios, resultados esperados y
limpieza solo de los registros creados; enlaza las peticiones de Postman.]
````

Los enlaces entre corchetes son marcadores que debes reemplazar por rutas existentes. Para P2, usa su [contrato y comprobación con Postman](../p2-api-relacional/README.md) y sus [peticiones de ejemplo](../p2-api-relacional/Postmans%20de%20ejemplo.md). Si creas una especificación manual como se explica en [OpenAPI](2-openapi-swagger.md), enlaza el archivo realmente guardado: no inventes una URL `/v3/api-docs` o `/swagger-ui` si no existe.

## 3. Si documentas una API con seguridad

No copies la sección de P2 a P3. En [P3](../p3-api-seguridad/README.md) explica el flujo completo: `GET /api/csrf`, conservar cookie de sesión, `POST /api/login` con formulario y token, obtener un **nuevo** token después del login y enviarlo en escrituras y logout. Un usuario autenticado puede leer; solo `ENCARGADO` escribe. Explica 401, 403, logout y renovación del token, y que Postman conserva cookies. CSRF protege frente a peticiones no deseadas con cookies y no sustituye al control de roles.

Nunca publiques contraseñas reales, cookies, tokens, claves ni URL privadas. Utiliza marcadores y variables de entorno; las cuentas explícitamente demo de P3 son solo para aprendizaje local. No pegues secretos en servicios externos. La documentación de seguridad debe indicar qué protección existe y qué falta, no dar por seguro un despliegue.

## 4. Lista final

- ¿Puede alguien preparar una base aislada y arrancar desde los comandos indicados?
- ¿Las rutas, estados, campos y ejemplos coinciden con la versión real? ¿Los ids son ejemplos?
- ¿Se distingue P2 sin seguridad de P3 con sesión y CSRF?
- ¿Todos los enlaces y comandos existen? ¿Se explican límites, errores y alternativas de configuración?
- ¿No hay secretos ni se presenta `ddl-auto=update` como migración segura?
- Tras cambiar código o contrato, actualiza el README y OpenAPI y repite las peticiones en Postman.
