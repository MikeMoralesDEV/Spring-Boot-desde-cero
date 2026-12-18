package com.example.observatorio.repositorio;

import com.example.observatorio.modelo.ProyectoObservado;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repositorio de acceso al almacén local MariaDB/MySQL.
 *
 * Spring Data JPA implementa estas operaciones a partir de la interfaz; no hace
 * falta escribir a mano el SQL de las consultas básicas.
 */
public interface ProyectoObservadoRepositorio extends JpaRepository<ProyectoObservado, Long> {

    /** Devuelve los datos guardados ordenados por popularidad para la tabla. */
    List<ProyectoObservado> findAllByOrderByEstrellasDesc();
}
