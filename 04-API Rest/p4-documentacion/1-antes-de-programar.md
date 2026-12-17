# P4 · Antes de programar una API

[Fase de API REST](../README.md) · [P2: API relacional](../p2-api-relacional/README.md) · [OpenAPI](2-openapi-swagger.md) · [README](3-readme-api.md)

Antes de escribir un controlador necesitas saber **qué problema resolver**, para quién y cómo podrá usarse el resultado. No hay un documento universal que siempre se entregue completo: una persona cliente, analista, equipo de producto o responsable técnico puede aportar parte de la información. Tu trabajo también consiste en preguntar, acordar lo que falta y dejar constancia. Una suposición no es un requisito aprobado.

## 1. ¿Qué puedes recibir?

| Información | Pregunta que responde | Ejemplo inspirado en P2 |
|---|---|---|
| Encargo funcional | ¿Para qué y para quién? | Registrar especies y animales y consultar su información desde un cliente HTTP. |
| Reglas de negocio | ¿Qué está permitido en el dominio? | Todo animal pertenece a una especie existente; no se borra una especie con animales asociados. |
| Modelo de datos | ¿Qué información y relaciones se guardan? | Especie 1 — N animales; cada animal tiene una clave ajena obligatoria a especie. |
| Contrato de la API | ¿Qué pueden enviar y recibir los clientes? | `POST /api/animales` recibe JSON y devuelve 201 con el animal creado y `Location`. |
| DTO | ¿Qué campos viajan en cada dirección? | Entra `especieId`; sale `especie` con `id` y `nombre`. |
| Identidad y permisos | ¿Quién puede consultar o modificar? | En P2 no hay autenticación ni autorización; P3 añade sesión y roles. |
| Criterios de aceptación | ¿Cómo comprobamos que se cumple el acuerdo? | Si hay animales asociados, borrar su especie devuelve 409 y no elimina los datos. |

Un **requisito funcional** describe una capacidad observable; una **regla de negocio** restringe su comportamiento. Un requisito no funcional puede indicar rendimiento, disponibilidad, privacidad o compatibilidad, por ejemplo una versión de Java aceptada. Hay que concretar cómo se comprobará; «que sea rápida» no basta.

## 2. Qué viene acordado y qué decide el equipo

Puede existir ya un contrato que otro cliente necesita respetar, una base heredada, reglas legales o una política de seguridad. Son restricciones: no las cambies unilateralmente. Otras decisiones pueden estar abiertas: nombres de rutas, formato de errores, diseño de DTO, índices o tecnologías. Propón alternativas, consulta a quienes usan y mantienen la API y registra la decisión. Un diseño de base de datos o un DTO también pueden entregarse ya impuestos; no son siempre decisiones libres del equipo.

El contrato es el **acuerdo de comportamiento observable**, no necesariamente un archivo concreto. Incluye rutas, métodos HTTP, campos, estados, reglas y permisos. Puede expresarse en texto y ejemplos, y formalizarse parcialmente en OpenAPI. La implementación debe cumplirlo. Si una regla cambia, acuerda el impacto en clientes y versiones, actualiza implementación y documentación y compruébalas juntas.

## 3. Del encargo al diseño: ejemplo P2

1. **Aclarar el dominio.** «Cada animal tiene una especie existente». Pregunta qué ocurre al borrar una especie usada. En P2 se rechaza; no se borran animales en cascada.
2. **Dibujar los datos.** Una especie tiene `id` y `nombre`; un animal, `id`, `nombre`, `edad` y la referencia obligatoria a su especie. Es un modelo conceptual: [las entidades de P2](../p2-api-relacional/README.md) detallan cómo se implementa en tablas JPA. Un id lo genera la base; no hay datos iniciales obligatorios.
3. **Separar entidad y DTO.** La entidad representa datos persistidos; un **DTO** (*Data Transfer Object*, objeto de transporte) define los datos que entran o salen. Para crear un animal se envía `{"nombre":"Luna","edad":3,"especieId":1}`. La respuesta puede ser `{"id":2,"nombre":"Luna","edad":3,"especie":{"id":1,"nombre":"Perro"}}`. El 1 debe existir y los ids reales varían.
4. **Concretar reglas verificables.** Nombre obligatorio no blanco, máximo 80 caracteres, guardado sin espacios al principio ni al final; edad entera de 0 a 100; `especieId` positivo y existente. JSON con campos desconocidos o tipos incorrectos se rechaza. Los DTO limitan campos, pero **no identifican ni autorizan** al cliente.
5. **Precisar HTTP.** POST correcto devuelve 201 y `Location`; GET por id devuelve 200 o 404; DELETE de especie referenciada devuelve 409; petición inválida, 400. PUT recibe todos los campos editables. La [documentación de OpenAPI](2-openapi-swagger.md) desarrolla varios casos y no sustituye al contrato completo de P2.
6. **Acordar seguridad.** P2 es un ejemplo local sin login: cualquiera con acceso puede leer y escribir; no debe publicarse así. En [P3](../p3-api-seguridad/README.md), distinto proyecto, los GET requieren sesión y las escrituras exigen rol `ENCARGADO` y token CSRF. No atribuyas a P2 los permisos de P3.

## 4. Convertir acuerdos en aceptación

Un criterio de aceptación es una condición observable que permite comprobar una funcionalidad, no un detalle interno de implementación. Ejemplos con una base aislada:

* **Dado** que existe una especie con id E, **cuando** envío un animal válido que referencia E, **entonces** recibo 201, `Location` y un DTO con esa especie. E se sustituye por el id real.
* **Dado** que el animal sigue asociado a E, **cuando** intento borrar E, **entonces** recibo 409 y ambos siguen disponibles.
* **Cuando** envío edad 101, **entonces** recibo 400 y no se crea el animal.
* **Cuando** pido un id positivo inexistente, **entonces** recibo 404.

En Postman prepara datos propios, envía cada petición, compara estado, cabeceras, cuerpo y estado posterior; guarda los resultados o anota los pasos repetibles. Negocia también casos ausentes, errores, filtros, paginación, acceso y límites. Antes de desarrollar, identifica dudas y dependencias; al terminar, comprueba los criterios y mantén el contrato al día.
