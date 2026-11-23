# Pruebas de persistencia con Spring Data JPA

Este proyecto muestra cómo comprobar con JUnit que Hibernate y Spring Data JPA guardan y recuperan datos de una base H2 real. No utiliza un servidor web ni necesita MariaDB.

- Lee primero la [guía de recorrido](GUIA.md).
- El proyecto Maven está en `proyecto`.
- Las pruebas están en `proyecto/src/test/java`.

Desde la carpeta `proyecto`, ejecuta:

```powershell
.\mvnw.cmd test
```

Maven compila la aplicación y ejecuta las pruebas; al final muestra cuántas han pasado y si hubo errores o fallos.
