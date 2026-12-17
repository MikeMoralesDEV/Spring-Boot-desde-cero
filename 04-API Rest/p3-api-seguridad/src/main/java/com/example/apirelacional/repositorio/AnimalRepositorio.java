package com.example.apirelacional.repositorio;

import com.example.apirelacional.modelo.Animal;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AnimalRepositorio extends JpaRepository<Animal, Long> {
    boolean existsByEspecieId(Long especieId);

    // EntityGraph carga la especie necesaria para construir cada DTO sin hacer
    // una consulta adicional por animal; el recuento de Page sigue separado.
    @Override @EntityGraph(attributePaths = "especie")
    Page<Animal> findAll(Pageable pagina);
    @EntityGraph(attributePaths = "especie")
    Page<Animal> findByNombreContainingIgnoreCase(String nombre, Pageable pagina);
    @EntityGraph(attributePaths = "especie")
    Page<Animal> findByEspecieId(Long especieId, Pageable pagina);
    @EntityGraph(attributePaths = "especie")
    Page<Animal> findByNombreContainingIgnoreCaseAndEspecieId(String nombre, Long especieId, Pageable pagina);
}
