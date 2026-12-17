package com.example.apirelacional.repositorio;

import com.example.apirelacional.modelo.Especie;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EspecieRepositorio extends JpaRepository<Especie, Long> {
    Page<Especie> findByNombreContainingIgnoreCase(String nombre, Pageable pagina);
}
