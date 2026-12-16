# P3 — Ejemplo guiado de cookies

Este proyecto pequeño prepara la [práctica evaluable P3](../practicas/P3_enunciado.md).
Se centra solo en una preferencia guardada en el navegador; **no es la solución
del login, el registro y los roles** de la práctica. Para esos conceptos consulta
[P2](../p2-registro-y-roles/README.md).

## Ejecutar y observar

Necesitas Java 23; no necesitas MariaDB. Desde esta carpeta:

```powershell
.\mvnw.cmd spring-boot:run
```

1. Abre `http://localhost:8080`. Por defecto, la vista es amplia.
2. Selecciona **Compacta** y pulsa **Guardar preferencia**. Las tarjetas
   cambian de separación y el texto muestra la preferencia actual.
3. En las herramientas del navegador abre **Application/Almacenamiento →
   Cookies** y busca `vista=compacta`. En **Network/Red** observa la respuesta
   `POST /preferencia`: incluye `Set-Cookie` y una redirección. En el siguiente
   `GET /`, el navegador envía la cookie.
4. Recarga la página: la preferencia permanece. Selecciona **Amplia** para
   cambiarla. Si eliminas la cookie desde DevTools y recargas, se usa amplia.

## Qué ocurre en el código

- `PreferenciaControlador.guardar` recibe el valor del formulario, acepta solo
  `amplia` o `compacta` y construye `ResponseCookie`. La cabecera `Set-Cookie`
  indica al navegador qué guardar; la respuesta redirige después al inicio.
- En la siguiente petición, `@CookieValue` lee `vista`. Si la cookie no está
  presente o tiene otro valor, el controlador muestra la opción amplia.
  `Model` lleva ese valor a la plantilla **solo para esa petición**.
- Thymeleaf aplica una clase CSS según el valor; por eso la preferencia cambia
  visiblemente la separación. El formulario utiliza `th:action`, que añade
  el token CSRF necesario para el POST con Spring Security.

La cookie dura siete días (`Max-Age`), usa `Path`, `HttpOnly` y `SameSite=Lax`.
`Secure` se activa cuando la petición llega por HTTPS; en HTTP local se omite
para poder practicar. En producción se necesita HTTPS y una configuración
correcta si hay un proxy delante de la aplicación.

**No guardes contraseñas ni datos sensibles en esta cookie**: el navegador
conserva su contenido y la persona usuaria puede verlo o modificarlo.
Una cookie es distinta de `HttpSession`: aquí `vista=compacta` viaja en el
cliente; en el login de P2 el servidor mantiene el estado autenticado y
`JSESSIONID` identifica la sesión. En este ejemplo puede aparecer también
`JSESSIONID` para conservar el token CSRF, pero **no hay usuario autenticado**.

Para comprobar el ejemplo automáticamente: `.\mvnw.cmd test`.
