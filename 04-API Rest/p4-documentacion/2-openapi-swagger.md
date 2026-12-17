# P4 · Documentar una API con OpenAPI y Swagger

[Antes de programar](1-antes-de-programar.md) · [README de una API](3-readme-api.md) · [Contrato completo de P2](../p2-api-relacional/README.md)

## 1. De cero: contrato, especificación e interfaz

Un **endpoint** es una operación identificada por un método HTTP y una ruta, como `GET /api/animales/{id}`. Su documentación explica para qué sirve, parámetros, cuerpo de petición (*request*), respuesta (*response*), cabeceras y posibles errores. El **contrato** es el acuerdo completo de comportamiento entre API y clientes: incluye también reglas y permisos que quizá necesiten explicación adicional.

**OpenAPI Specification (OAS)** es un formato normalizado para describir una API HTTP en un documento **JSON o YAML**. Un esquema describe la forma y restricciones de los datos; un ejemplo muestra valores concretos. `paths` relaciona rutas y métodos; `responses` describe respuestas por estado; `components/schemas` reutiliza esquemas mediante `$ref`. La versión `openapi` indica la versión del formato, mientras que `info.version` identifica la versión de la descripción de la API. JSON usa llaves y comas; YAML usa indentación. No son programas que implementen las operaciones.

**Swagger UI** es una herramienta que lee OpenAPI y presenta documentación visual navegable; puede ofrecer botones para probar operaciones. La vista visual se construye a partir del documento, pero eso **no significa que el documento se haya generado a partir del código**. **Swagger Editor** permite editar y validar una especificación y previsualizarla. **Postman** sigue siendo aquí el cliente para enviar peticiones y verificar respuestas; ni Postman ni una interfaz visual sustituyen el acuerdo ni garantizan que la aplicación lo cumpla.

## 2. Qué documentar y cómo leer P2

Para cada operación anota intención, método y ruta, parámetros de ruta o consulta, campos obligatorios y tipos, contenido y cabeceras HTTP, estados, respuestas y seguridad. Un cuerpo JSON se envía con `Content-Type: application/json`. En una creación, `Location` señala el recurso creado. Un error debe indicar **cuándo** ocurre además de su código.

La siguiente especificación es una **selección didáctica manual**, no el catálogo completo de P2: cubre crear y consultar animales y eliminar especies. Para el CRUD, filtros, ordenación y paginación completos consulta [P2](../p2-api-relacional/README.md). En particular, GET de colecciones devuelve un objeto con `contenido`, `pagina`, `tamano`, `totalElementos`, `totalPaginas`, `primera` y `ultima`, no un array directo. `nombre` filtra por fragmento; animales admite además `especieId`. `pagina` empieza en 0, `tamano` está entre 1 y 100, y hay campos de orden permitidos; verifica sus detalles en P2.

Ejemplos con una especie existente `{"id":1,"nombre":"Perro"}` y un animal nuevo con id 2; **usa los ids reales de tu base**:

| Petición | Resultado esperado y significado |
|---|---|
| `POST /api/animales`, `{"nombre":"Luna","edad":3,"especieId":1}` | 201, `Location` y `{"id":2,"nombre":"Luna","edad":3,"especie":{"id":1,"nombre":"Perro"}}`. |
| `GET /api/animales/2` | 200 con ese DTO de salida; sin cuerpo de petición. |
| `POST /api/animales` con edad 101 | 400: validación fallida; `campos.edad` explica el límite. |
| `GET /api/animales/999999` si ese id no existe | 404: animal no encontrado. Un `especieId` positivo inexistente al crear también causa 404, con mensaje de especie. |
| `DELETE /api/especies/1` mientras tenga animales | 409: relación existente; no borra especie ni animales. Si no tiene animales y existe, 204 sin cuerpo. |

Los errores controlados de P2 contienen `fecha`, `estado`, `mensaje` y `campos`; la fecha cambia y `campos` puede estar vacío. Los errores de infraestructura o rutas no contempladas pueden tener otro formato. Un 500 no es un error de validación.

## 3. Especificación manual funcional para P2

Este bloque es un documento OpenAPI **3.0.3 completo pero parcial en cobertura**. Copia todo el bloque, sin las marcas de código, en un archivo de texto UTF-8 llamado `openapi-p2.json`. No es una respuesta obtenida del servidor ni se actualiza sola. Los valores `1`, `2`, las fechas y nombres son ejemplos, no datos garantizados. No incluye seguridad porque describe P2, que no tiene autenticación ni autorización.

```json
{
  "openapi": "3.0.3",
  "info": {
    "title": "P2 - selección de especies y animales",
    "version": "1.0.0",
    "description": "Descripción manual parcial de la API local P2, sin autenticación."
  },
  "servers": [{"url": "http://localhost:8080", "description": "P2 local"}],
  "paths": {
    "/api/animales": {
      "post": {
        "summary": "Crear un animal",
        "description": "La especie debe existir. Se rechazan propiedades desconocidas.",
        "requestBody": {
          "required": true,
          "content": {
            "application/json": {
              "schema": {"$ref": "#/components/schemas/AnimalPeticion"},
              "example": {"nombre": "Luna", "edad": 3, "especieId": 1}
            }
          }
        },
        "responses": {
          "201": {
            "description": "Animal creado",
            "headers": {"Location": {"description": "URL del animal creado", "schema": {"type": "string", "format": "uri"}}},
            "content": {
              "application/json": {
                "schema": {"$ref": "#/components/schemas/AnimalRespuesta"},
                "example": {"id": 2, "nombre": "Luna", "edad": 3, "especie": {"id": 1, "nombre": "Perro"}}
              }
            }
          },
          "400": {"$ref": "#/components/responses/Invalido"},
          "404": {"description": "La especie indicada no existe", "content": {"application/json": {
            "schema": {"$ref": "#/components/schemas/Error"},
            "example": {"fecha": "2026-01-01T10:00:00Z", "estado": 404, "mensaje": "Especie no encontrada", "campos": {}}
          }}},
          "409": {"description": "Violación de integridad", "content": {"application/json": {
            "schema": {"$ref": "#/components/schemas/Error"}
          }}}
        }
      }
    },
    "/api/animales/{id}": {
      "parameters": [{"$ref": "#/components/parameters/Id"}],
      "get": {
        "summary": "Consultar un animal",
        "responses": {
          "200": {"description": "Animal encontrado", "content": {"application/json": {
            "schema": {"$ref": "#/components/schemas/AnimalRespuesta"},
            "example": {"id": 2, "nombre": "Luna", "edad": 3, "especie": {"id": 1, "nombre": "Perro"}}
          }}},
          "400": {"$ref": "#/components/responses/IdInvalido"},
          "404": {"description": "Animal no encontrado", "content": {"application/json": {
            "schema": {"$ref": "#/components/schemas/Error"},
            "example": {"fecha": "2026-01-01T10:00:00Z", "estado": 404, "mensaje": "Animal no encontrado", "campos": {}}
          }}}
        }
      }
    },
    "/api/especies/{id}": {
      "parameters": [{"$ref": "#/components/parameters/Id"}],
      "delete": {
        "summary": "Eliminar una especie",
        "description": "Se rechaza si hay animales asociados.",
        "responses": {
          "204": {"description": "Eliminada, sin cuerpo"},
          "400": {"$ref": "#/components/responses/IdInvalido"},
          "404": {"description": "Especie no encontrada", "content": {"application/json": {
            "schema": {"$ref": "#/components/schemas/Error"},
            "example": {"fecha": "2026-01-01T10:00:00Z", "estado": 404, "mensaje": "Especie no encontrada", "campos": {}}
          }}},
          "409": {"description": "Especie referenciada o conflicto de integridad", "content": {"application/json": {
            "schema": {"$ref": "#/components/schemas/Error"},
            "example": {"fecha": "2026-01-01T10:00:00Z", "estado": 409, "mensaje": "La especie está referenciada por animales", "campos": {}}
          }}}
        }
      }
    }
  },
  "components": {
    "parameters": {
      "Id": {"name": "id", "in": "path", "required": true, "description": "Entero positivo válido en rango long", "schema": {"type": "integer", "format": "int64", "minimum": 1}}
    },
    "schemas": {
      "AnimalPeticion": {
        "type": "object",
        "additionalProperties": false,
        "required": ["nombre", "edad", "especieId"],
        "properties": {
          "nombre": {"type": "string", "maxLength": 80, "description": "Obligatorio y no blanco; se recortan espacios exteriores"},
          "edad": {"type": "integer", "minimum": 0, "maximum": 100},
          "especieId": {"type": "integer", "format": "int64", "minimum": 1, "description": "Id de una especie existente"}
        }
      },
      "EspecieRespuesta": {
        "type": "object",
        "required": ["id", "nombre"],
        "properties": {"id": {"type": "integer", "format": "int64"}, "nombre": {"type": "string"}}
      },
      "AnimalRespuesta": {
        "type": "object",
        "required": ["id", "nombre", "edad", "especie"],
        "properties": {
          "id": {"type": "integer", "format": "int64"},
          "nombre": {"type": "string"},
          "edad": {"type": "integer"},
          "especie": {"$ref": "#/components/schemas/EspecieRespuesta"}
        }
      },
      "Error": {
        "type": "object",
        "required": ["fecha", "estado", "mensaje", "campos"],
        "properties": {
          "fecha": {"type": "string", "format": "date-time"},
          "estado": {"type": "integer"},
          "mensaje": {"type": "string"},
          "campos": {"type": "object", "additionalProperties": {"type": "string"}}
        }
      }
    },
    "responses": {
      "Invalido": {"description": "Validación o JSON inválido", "content": {"application/json": {
        "schema": {"$ref": "#/components/schemas/Error"},
        "example": {"fecha": "2026-01-01T10:00:00Z", "estado": 400, "mensaje": "Revisa los campos enviados", "campos": {"edad": "máximo 100"}}
      }}},
      "IdInvalido": {"description": "Id inválido", "content": {"application/json": {
        "schema": {"$ref": "#/components/schemas/Error"},
        "example": {"fecha": "2026-01-01T10:00:00Z", "estado": 400, "mensaje": "El id debe ser un entero positivo válido", "campos": {}}
      }}}
    }
  }
}
```

### Interpretación

`required` enumera campos obligatorios, `additionalProperties: false` expresa que no se admiten campos extra y `minimum`/`maximum` acotan números. La descripción completa la regla de nombre no blanco y existencia de especie; un esquema por sí solo no comprueba la base ni todas las reglas del servidor. `AnimalPeticion` solo contiene entrada; `AnimalRespuesta` anida `EspecieRespuesta`. La respuesta 204 no tiene `content`. Los ejemplos de error ilustran casos concretos: con JSON mal formado el mensaje de 400 es diferente.

## 4. Verla paso a paso, sin modificar código Java

1. Guarda el JSON anterior en `openapi-p2.json`. Es una especificación escrita a mano para la API de Spring Boot **4.1.1** de P2; no requiere añadir dependencias ni presupone compatibilidad de una versión de integración automática.
2. Abre [Swagger Editor](https://editor.swagger.io/). Sustituye el contenido de ejemplo por el JSON copiado y revisa los avisos del editor. A la derecha aparece la documentación visual; despliega operaciones, esquemas, estados y ejemplos. Puede usarse solo para leer: no es necesario arrancar la API.
3. Si quieres que el propio proyecto sirva el documento, coloca una copia en `src/main/resources/static/openapi-p2.json` **dentro de P2**, arranca P2 siguiendo su README y visita `http://localhost:8080/openapi-p2.json`. Esa ruta sirve un archivo estático manual: **no** instala Swagger UI, **no** crea `/v3/api-docs` ni inspecciona el código. Vuelve a copiar el documento al cambiar el contrato y reinicia si el recurso empaquetado no se ha actualizado. En este material no se modifica P2.
4. Para verificar comportamiento, arranca P2 con una base aislada, crea primero una especie y usa su id en Postman. Prueba los casos de la tabla y compara cabeceras, cuerpo y estados con el contrato. Si usas `Try it out` desde una página externa, el navegador puede bloquear peticiones a localhost por CORS, contenido mixto u otras políticas; no desactives seguridad para evitarlo. Postman no está sujeto a CORS del navegador.

La página externa es un servicio de terceros: usa únicamente este ejemplo público sin datos sensibles, nunca contraseñas, cookies, tokens, datos reales o especificaciones confidenciales. Para documentación privada usa una instalación local aprobada por tu equipo. Un despliegue profesional debe decidir si el documento y la interfaz son públicos o requieren control de acceso; publicar documentación no protege los endpoints.

## 5. P2 no es P3

Este documento describe solo P2: no requiere login, por lo que cualquier cliente con acceso puede leer y escribir. No la expongas a Internet. [P3](../p3-api-seguridad/README.md) es otra aplicación: leer requiere sesión; escribir requiere `ENCARGADO` y token CSRF. Su login usa formulario, una cookie identifica la sesión y el token se obtiene antes y después del login. Si documentas P3, describe esas operaciones, cookies, 401, 403 y el flujo CSRF reales; no reutilices esta especificación sin ampliarla y revisarla. No incluyas valores reales de credenciales, cookies ni tokens.

## 6. Mantener la documentación útil

Al cambiar una regla o endpoint, acuerda el impacto en clientes, actualiza implementación, especificación y README, y repite en Postman casos de éxito y error. Un validador comprueba estructura, no que la API cumpla lo escrito. Puedes ampliar el documento con las demás operaciones de P2, respuestas de paginación, límites y ejemplos, contrastándolos siempre con el código y peticiones reales.

Referencias: [estructura OpenAPI 3.0](https://swagger.io/docs/specification/v3_0/basic-structure/), [Swagger Editor](https://swagger.io/open-source/swagger-editor/) y [Swagger UI](https://swagger.io/open-source/swagger-ui/).
