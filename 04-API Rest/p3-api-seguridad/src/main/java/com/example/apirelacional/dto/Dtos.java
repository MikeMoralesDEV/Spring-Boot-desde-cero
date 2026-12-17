package com.example.apirelacional.dto;

import jakarta.validation.constraints.*;
import java.util.List;
import org.springframework.data.domain.Page;

// Estos records son contratos de transporte, no entidades ni tablas JPA.
// Un record declara sus componentes entre paréntesis y Java genera, entre
// otros, el constructor y los métodos de lectura nombre(), edad(), etc.
// Separar entrada y salida permite elegir campos diferentes para cada dirección.
public final class Dtos {
    private Dtos() {}

    // Solo se puede enviar nombre: la configuración JSON rechaza campos
    // desconocidos, como id. @Valid en el controlador aplica las anotaciones.
    public record EspeciePeticion(
            @NotBlank(message = "es obligatorio") @Size(max = 80, message = "máximo 80 caracteres")
            String nombre) {}

    // especieId es un número de entrada, no una especie creada por el cliente.
    // El servicio busca la entidad existente antes de asignar la relación.
    public record AnimalPeticion(
            @NotBlank(message = "es obligatorio") @Size(max = 80, message = "máximo 80 caracteres")
            String nombre,
            @NotNull(message = "es obligatoria") @Min(value = 0, message = "mínimo 0")
            @Max(value = 100, message = "máximo 100") Integer edad,
            @NotNull(message = "es obligatorio") @Positive(message = "debe ser positivo") Long especieId) {}

    // El servicio construye explícitamente estos DTO a partir de las entidades.
    // La respuesta incluye el id generado y la especie anidada con solo id y
    // nombre: no se devuelve la entidad JPA ni todos sus posibles campos.
    public record EspecieRespuesta(Long id, String nombre) {}
    public record AnimalRespuesta(Long id, String nombre, Integer edad, EspecieRespuesta especie) {}

    // <T> es un parámetro de tipo: Pagina<AnimalRespuesta> contiene una
    // List<AnimalRespuesta>; Pagina<EspecieRespuesta>, una lista de especies.
    // El método estático declara su propio <T> y convierte Page<T> en Pagina<T>.
    // No devolvemos Page directamente: controlamos el formato JSON de la página.
    public record Pagina<T>(List<T> contenido, int pagina, int tamano, long totalElementos,
                            int totalPaginas, boolean primera, boolean ultima) {
        public static <T> Pagina<T> desde(Page<T> page) {
            return new Pagina<>(page.getContent(), page.getNumber(), page.getSize(),
                    page.getTotalElements(), page.getTotalPages(), page.isFirst(), page.isLast());
        }
    }
}
