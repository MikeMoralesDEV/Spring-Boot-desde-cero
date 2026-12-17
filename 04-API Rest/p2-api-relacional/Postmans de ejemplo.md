# P2: peticiones de ejemplo para Postman

Estos ejemplos guardan y modifican datos reales. Antes de empezar, crea la base independiente de P2 y arranca la aplicación siguiendo el [README](README.md). P1, P2 y P3 usan el puerto 8080 por defecto: ejecuta solo una de ellas a la vez o cambia el puerto y las URL.

En Postman selecciona **New → HTTP**, elige el método y copia la URL. Para un cuerpo JSON usa **Body → raw → JSON** y pega el bloque indicado; Postman enviará `Content-Type: application/json`. Pulsa **Send** y observa **Status**, **Body** y **Headers**.

**Importante:** todos los números `1` en los ejemplos de id son orientativos. Anota el id real de cada especie y cada animal creado y sustitúyelo en las URL y cuerpos posteriores. No tienen por qué coincidir. En los cuerpos JSON los ids son números, sin comillas.

## 1. Crear una especie

**POST** `http://localhost:8080/api/especies`

Body → raw → JSON:

```json
{
  "nombre": "Perro"
}
```

Respuesta: **201**, el objeto con su id y la cabecera `Location`. Anota el **id de especie**. Puedes repetir la petición con `"Gato"` para crear otra.

## 2. Consultar especies

**GET** `http://localhost:8080/api/especies`

Respuesta: **200**, con `contenido` y datos de paginación. También puedes buscar por nombre:

**GET** `http://localhost:8080/api/especies?nombre=per&pagina=0&tamano=5&ordenar=nombre&direccion=asc`

Para una especie concreta usa **GET** `http://localhost:8080/api/especies/1`, sustituyendo `1` por su id.

## 3. Crear un animal de esa especie

**POST** `http://localhost:8080/api/animales`

Body → raw → JSON, cambiando `1` por el id real de la especie:

```json
{
  "nombre": "Luna",
  "edad": 3,
  "especieId": 1
}
```

Respuesta: **201**, cabecera `Location` y un objeto parecido a este:

```json
{
  "id": 1,
  "nombre": "Luna",
  "edad": 3,
  "especie": {
    "id": 1,
    "nombre": "Perro"
  }
}
```

Los ids mostrados son solo un ejemplo. Anota el **id del animal**, que no tiene por qué ser el mismo que el de su especie. La entrada lleva `especieId`; la respuesta incluye un objeto `especie` con los datos que el DTO de salida permite mostrar.

## 4. Consultar, filtrar y paginar

Para un animal, sustituye `1` por el id real del animal:

**GET** `http://localhost:8080/api/animales/1`

Para filtrar por nombre y especie, sustituye `1` por el id real de la especie:

**GET** `http://localhost:8080/api/animales?nombre=lu&especieId=1&pagina=0&tamano=5&ordenar=nombre&direccion=asc`

Ambas responden **200**. La segunda devuelve un objeto con `contenido`, `pagina`, `tamano`, `totalElementos`, `totalPaginas`, `primera` y `ultima`. Si no hay coincidencias, `contenido` es `[]`.

## 5. Actualizar

**PUT** `http://localhost:8080/api/animales/1`

Sustituye el `1` de la URL por el id del animal y el del JSON por el id de una especie existente. Envía todos los campos:

```json
{
  "nombre": "Luna",
  "edad": 4,
  "especieId": 1
}
```

Respuesta: **200** con los datos actualizados. Para renombrar una especie, usa **PUT** `http://localhost:8080/api/especies/1` con el id de especie real y este cuerpo:

```json
{
  "nombre": "Canino"
}
```

Consulta de nuevo el animal: su DTO de salida muestra el nombre actualizado de la especie relacionada.

## 6. Comprobar errores y DTO

**POST** `http://localhost:8080/api/animales` con un id de especie real y un campo extra:

```json
{
  "id": 99,
  "nombre": "Sol",
  "edad": 2,
  "especieId": 1
}
```

Respuesta: **400**. `id` no forma parte del DTO de entrada. Prueba también edad `101` (**400**) o una `especieId` positiva que no exista (**404**). No se crea el animal.

Con un animal aún asociado, **DELETE** `http://localhost:8080/api/especies/1`, sustituyendo `1` por el id de su especie, responde **409**: no se borra una especie referenciada.

## 7. Eliminar los datos creados

1. **DELETE** `http://localhost:8080/api/animales/1`, con el id real del animal → **204** sin cuerpo.
2. **DELETE** `http://localhost:8080/api/especies/1`, con el id real de la especie → **204** si no quedan animales asociados.

Si creaste más animales o especies, elimínalos en ese orden. Borra solo los datos de tu práctica, no datos ajenos.
