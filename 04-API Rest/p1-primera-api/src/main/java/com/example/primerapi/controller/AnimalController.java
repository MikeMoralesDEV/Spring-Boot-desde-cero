package com.example.primerapi.controller;

import com.example.primerapi.dto.AnimalPeticion;
import com.example.primerapi.dto.AnimalRespuesta;
import com.example.primerapi.exception.IdInvalidoException;
import com.example.primerapi.service.AnimalService;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

// A diferencia de @Controller con Thymeleaf, los valores devueltos van al cuerpo
// de la respuesta HTTP. Spring utiliza Jackson para convertirlos a JSON.
@RestController
// Prefijo común: cada ruta de los métodos se añade a /api/animales.
@RequestMapping("/api/animales")
public class AnimalController {
    private final AnimalService service;

    // Spring inyecta el servicio; el controlador delega en él las operaciones con datos.
    public AnimalController(AnimalService service) {
        this.service = service;
    }

    // GET /api/animales: sin ruta adicional, usa el prefijo de la clase.
    // Spring devuelve la lista como JSON con estado 200; si está vacía, devuelve [].
    @GetMapping
    public List<AnimalRespuesta> listar() {
        return service.listar();
    }

    // GET /api/animales/1: {id} identifica el fragmento variable de la ruta.
    // @PathVariable recoge ese valor; lo recibimos como texto para validarlo nosotros.
    // Si existe, se devuelve el DTO como JSON con estado 200.
    @GetMapping("/{id}")
    public AnimalRespuesta obtener(@PathVariable String id) {
        return service.obtener(convertirId(id));
    }

    // POST /api/animales: @RequestBody pide a Spring que lea el cuerpo JSON.
    // Jackson lo convierte en AnimalPeticion y @Valid comprueba sus restricciones
    // antes de entrar en el método. El DTO de entrada no incluye el id.
    @PostMapping
    public ResponseEntity<AnimalRespuesta> crear(@Valid @RequestBody AnimalPeticion peticion) {
        AnimalRespuesta creado = service.crear(peticion);

        // Construimos la dirección del recurso creado a partir de la URL solicitada.
        // Por ejemplo: http://localhost:8080/api/animales/1.
        URI ubicacion = ServletUriComponentsBuilder.fromCurrentRequestUri()
                .path("/{id}").buildAndExpand(creado.id()).toUri();

        // ResponseEntity permite elegir estado, cabeceras y cuerpo de la respuesta.
        // created(...) establece 201 Created y la cabecera Location con la URI;
        // body(...) añade el DTO creado, que Spring convertirá a JSON.
        return ResponseEntity.created(ubicacion).body(creado);
    }

    // PUT /api/animales/1: recibe el id en la ruta y todos los campos editables
    // en el JSON. Si el servicio actualiza el animal, devuelve el DTO con 200.
    @PutMapping("/{id}")
    public AnimalRespuesta actualizar(@PathVariable String id, @Valid @RequestBody AnimalPeticion peticion) {
        return service.actualizar(convertirId(id), peticion);
    }

    // DELETE /api/animales/1: el id va en la ruta; no necesitamos cuerpo.
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable String id) {
        service.eliminar(convertirId(id));

        // Void indica que esta respuesta no lleva datos. noContent() fija el estado
        // 204 No Content y build() termina de construir la respuesta sin cuerpo.
        return ResponseEntity.noContent().build();
    }

    // Rechazamos letras, signos, cero y números fuera del rango de long.
    // GestorErrores transforma IdInvalidoException en una respuesta HTTP 400.
    private long convertirId(String valor) {
        try {
            if (!valor.matches("[0-9]+")) throw new IdInvalidoException();
            long id = Long.parseLong(valor);
            if (id <= 0) throw new IdInvalidoException();
            return id;
        } catch (NumberFormatException ex) {
            // parseLong falla cuando los dígitos representan un número demasiado grande.
            throw new IdInvalidoException();
        }
    }
}
