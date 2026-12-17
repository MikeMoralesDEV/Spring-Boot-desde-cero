package com.example.apirelacional.controlador;

import com.example.apirelacional.dto.Dtos.*;
import com.example.apirelacional.servicio.Servicio;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.Set;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

// Como en P1, @RestController devuelve datos que Jackson convierte en JSON;
// no selecciona una plantilla Thymeleaf como los controladores de P5.
// SeguridadConfig comprueba sesión, rol y CSRF antes de ejecutar estos métodos.
@RestController
@RequestMapping("/api/animales")
public class AnimalControlador {
    private final Servicio servicio;
    // Spring inyecta el servicio, que se ocupa de la lógica y la persistencia.
    public AnimalControlador(Servicio servicio) { this.servicio = servicio; }

    // GET /api/animales?nombre=lu&especieId=1: @RequestParam lee valores
    // de la URL, no del cuerpo JSON. required=false deja null si falta el filtro;
    // ambos filtros se combinan con AND y especieId identifica una especie.
    // defaultValue se aplica si el parámetro falta o está vacío: página 0,
    // tamaño 10, orden por id ascendente. Los recibimos como String y
    // Parametros los valida y construye Pageable con campos de orden permitidos.
    // El servicio devuelve Pagina<AnimalRespuesta>: contenido de DTO, no entidades.
    @GetMapping
    public Pagina<AnimalRespuesta> listar(
            @RequestParam(required = false) String nombre,
            @RequestParam(required = false) String especieId,
            @RequestParam(defaultValue = "0") String pagina,
            @RequestParam(defaultValue = "10") String tamano,
            @RequestParam(defaultValue = "id") String ordenar,
            @RequestParam(defaultValue = "asc") String direccion) {
        Long id = especieId == null ? null : Parametros.id(especieId);
        return servicio.animales(Parametros.nombre(nombre), id,
                Parametros.pagina(pagina, tamano, ordenar, direccion, Set.of("id", "nombre", "edad")));
    }
    // GET /api/animales/1: @PathVariable recoge el segmento {id}; se valida
    // antes de buscarlo. El DTO devuelto se convierte en JSON con estado 200.
    @GetMapping("/{id}")
    public AnimalRespuesta obtener(@PathVariable String id) {
        return servicio.animal(Parametros.id(id));
    }
    // POST /api/animales: @RequestBody pide a Jackson convertir el cuerpo
    // en AnimalPeticion; @Valid comprueba sus restricciones antes del método.
    // El cliente manda especieId, no una entidad ni el id del nuevo animal.
    // El servicio busca la especie, guarda la entidad y devuelve AnimalRespuesta.
    @PostMapping
    public ResponseEntity<AnimalRespuesta> crear(@Valid @RequestBody AnimalPeticion peticion) {
        AnimalRespuesta creado = servicio.crearAnimal(peticion);
        // URI es la dirección del recurso creado. Partimos de la URL de esta
        // petición, añadimos /{id} y sustituimos {id} por el id generado.
        URI uri = ServletUriComponentsBuilder.fromCurrentRequestUri().path("/{id}")
                .buildAndExpand(creado.id()).toUri();
        // ResponseEntity permite elegir estado, cabeceras y cuerpo: created
        // establece 201 y Location; body incluye el DTO que Jackson serializa.
        return ResponseEntity.created(uri).body(creado);
    }
    // PUT exige el DTO completo de entrada, incluido especieId; el id del
    // animal viene de la ruta. Devuelve el DTO actualizado con estado 200.
    @PutMapping("/{id}")
    public AnimalRespuesta actualizar(@PathVariable String id, @Valid @RequestBody AnimalPeticion peticion) {
        return servicio.actualizarAnimal(Parametros.id(id), peticion);
    }
    // DELETE no recibe cuerpo: si existe, elimina el animal y responde
    // 204 sin cuerpo. ResponseEntity<Void> expresa que no se devuelve contenido.
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable String id) {
        servicio.eliminarAnimal(Parametros.id(id));
        return ResponseEntity.noContent().build();
    }
}
