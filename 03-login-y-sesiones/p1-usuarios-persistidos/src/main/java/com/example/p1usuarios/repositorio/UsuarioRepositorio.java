package com.example.p1usuarios.repositorio;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.p1usuarios.modelo.Usuario;

public interface UsuarioRepositorio extends JpaRepository<Usuario, Long> {

	// Spring Data JPA genera la consulta a partir del nombre del método.
	Optional<Usuario> findByNombreUsuario(String nombreUsuario);

	// Se usa al crear la cuenta de demostración para no duplicarla en cada arranque.
	boolean existsByNombreUsuario(String nombreUsuario);
}
