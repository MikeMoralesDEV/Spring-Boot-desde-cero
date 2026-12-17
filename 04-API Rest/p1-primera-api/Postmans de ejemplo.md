# P1: peticiones de ejemplo para Postman

Estos ejemplos **modifican la base de datos configurada en P1**. Primero crea la base y arranca la aplicación siguiendo el [README](README.md). Deja el servidor abierto y realiza las peticiones en orden. P1, P2 y P3 usan el puerto 8080 por defecto: ejecuta solo una de ellas a la vez o cambia el puerto y las URL.

## Cómo enviar las peticiones

1. En Postman selecciona **New → HTTP**. Escoge el método indicado (`GET`, `POST`, `PUT` o `DELETE`) y copia la URL en la barra de dirección.
2. Si la petición incluye un JSON, selecciona **Body → raw → JSON** y copia el bloque en el cuerpo. Postman añadirá `Content-Type: application/json`.
3. Pulsa **Send**. Comprueba el código en **Status**, el contenido en **Body** y, cuando se indique, las cabeceras en **Headers**.

Los ejemplos suponen `localhost:8080`. Si cambiaste el puerto, modifica la dirección. El id `1` es solo un ejemplo: sustituye ese número por el **id real** que devuelva tu POST, tanto en las URL como en las peticiones posteriores.

## 1. Listar animales

**GET** `http://localhost:8080/api/animales`

Sin cuerpo. Respuesta: **200** y una lista JSON; `[]` si no hay animales.

## 2. Crear un animal

**POST** `http://localhost:8080/api/animales`

Body → raw → JSON:

```json
{
  "nombre": "Luna",
  "especie": "Perro",
  "edad": 3
}
```

Respuesta: **201** con el animal y su `id` generado. En **Headers**, `Location` contiene su URL. Anota el id para las siguientes peticiones. El id no se envía al crear.

## 3. Consultar el animal

**GET** `http://localhost:8080/api/animales/1`

Sustituye `1` por tu id. Sin cuerpo. Respuesta: **200** y el animal. Si el id positivo no existe, **404**.

## 4. Actualizar el animal

**PUT** `http://localhost:8080/api/animales/1`

Sustituye `1` por tu id. Body → raw → JSON:

```json
{
  "nombre": "Luna",
  "especie": "Perro",
  "edad": 4
}
```

Respuesta: **200** y los datos actualizados. PUT necesita los tres campos, aunque solo cambie uno. Repite el GET para comprobarlo.

## 5. Probar datos no válidos

**POST** `http://localhost:8080/api/animales`

Body → raw → JSON:

```json
{
  "nombre": "",
  "especie": "Gato",
  "edad": 101
}
```

Respuesta: **400** con errores de validación. Prueba también el siguiente cuerpo: el id lo genera el servidor y no se admite en la entrada, por lo que responde **400**.

```json
{
  "id": 99,
  "nombre": "Sol",
  "especie": "Gato",
  "edad": 2
}
```

## 6. Eliminar

**DELETE** `http://localhost:8080/api/animales/1`

Sustituye `1` por el id del animal que has creado. Sin cuerpo. Respuesta: **204** sin contenido. Un GET posterior de ese mismo id devuelve **404**. Elimina solo los datos que hayas creado para practicar.
