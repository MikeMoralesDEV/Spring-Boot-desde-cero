package com.example.pruebas.repositorio;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.pruebas.modelo.Libro;

/**
 * Spring Data JPA genera la implementación del repositorio al arrancar.
 */
public interface LibroRepositorio extends JpaRepository<Libro, Long> {
}
