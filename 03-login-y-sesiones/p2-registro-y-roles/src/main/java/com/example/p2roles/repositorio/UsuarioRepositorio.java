package com.example.p2roles.repositorio;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.p2roles.modelo.Usuario;

public interface UsuarioRepositorio extends JpaRepository<Usuario, Long> {

	// Spring Data JPA genera la consulta a partir del nombre del método.
	Optional<Usuario> findByNombreUsuario(String nombreUsuario);

	// Se usa tanto para la precarga idempotente como para avisar en el registro.
	// La columna unique de Usuario sigue siendo la garantía final en la base de datos.
	boolean existsByNombreUsuario(String nombreUsuario);
}
