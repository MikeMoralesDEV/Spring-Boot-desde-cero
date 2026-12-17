package com.example.apirelacional.controlador;

import com.example.apirelacional.dto.Dtos.*;
import com.example.apirelacional.servicio.Servicio;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.Set;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

// Como en P1, @RestController devuelve datos JSON, no vistas Thymeleaf.
// SeguridadConfig comprueba sesión, rol y CSRF antes de ejecutar estos métodos.
@RestController
@RequestMapping("/api/especies")
public class EspecieControlador {
    private final Servicio servicio;
    // Spring inyecta el servicio, que separa las reglas del protocolo HTTP.
    public EspecieControlador(Servicio servicio) { this.servicio = servicio; }

    // GET /api/especies?nombre=per: @RequestParam lee la URL, no un JSON.
    // required=false permite omitir nombre y entonces vale null. defaultValue
    // se aplica si el parámetro falta o está vacío: página 0, tamaño 10,
    // orden por id y dirección ascendente. Los recibimos como String para
    // validarlos en Parametros antes de construir Pageable; el conjunto
    // limita el orden a id o nombre. La respuesta es Pagina<EspecieRespuesta>,
    // una página de DTO de salida, no de entidades.
    @GetMapping
    public Pagina<EspecieRespuesta> listar(
            @RequestParam(required = false) String nombre,
            @RequestParam(defaultValue = "0") String pagina,
            @RequestParam(defaultValue = "10") String tamano,
            @RequestParam(defaultValue = "id") String ordenar,
            @RequestParam(defaultValue = "asc") String direccion) {
        return servicio.especies(Parametros.nombre(nombre),
                Parametros.pagina(pagina, tamano, ordenar, direccion, Set.of("id", "nombre")));
    }
    // GET /api/especies/1: @PathVariable recoge {id} de la ruta. Tras validar
    // el identificador, el servicio devuelve el DTO, convertido a JSON con 200.
    @GetMapping("/{id}")
    public EspecieRespuesta obtener(@PathVariable String id) {
        return servicio.especie(Parametros.id(id));
    }
    // POST /api/especies: @RequestBody pide a Jackson convertir el JSON en
    // EspeciePeticion, que solo admite nombre. @Valid comprueba restricciones
    // antes del método; el servicio guarda la entidad y devuelve otro DTO.
    @PostMapping
    public ResponseEntity<EspecieRespuesta> crear(@Valid @RequestBody EspeciePeticion peticion) {
        EspecieRespuesta creada = servicio.crearEspecie(peticion);
        // URI representa la dirección de la nueva especie. Se parte de la
        // URL solicitada y se sustituye {id} por el identificador generado.
        URI uri = ServletUriComponentsBuilder.fromCurrentRequestUri().path("/{id}")
                .buildAndExpand(creada.id()).toUri();
        // ResponseEntity controla la respuesta HTTP: created fija estado 201
        // y cabecera Location, y body añade el DTO que Jackson convierte a JSON.
        return ResponseEntity.created(uri).body(creada);
    }
    // PUT recibe el id de la ruta y el DTO completo, validado igual que en POST.
    // Sustituye todos los campos editables y devuelve el DTO actualizado con 200.
    @PutMapping("/{id}")
    public EspecieRespuesta actualizar(@PathVariable String id, @Valid @RequestBody EspeciePeticion peticion) {
        return servicio.actualizarEspecie(Parametros.id(id), peticion);
    }
    // DELETE sin cuerpo: el servicio comprueba si existen animales relacionados.
    // Si puede borrarse, ResponseEntity<Void> devuelve 204 y ningún contenido.
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable String id) {
        servicio.eliminarEspecie(Parametros.id(id));
        return ResponseEntity.noContent().build();
    }
}
