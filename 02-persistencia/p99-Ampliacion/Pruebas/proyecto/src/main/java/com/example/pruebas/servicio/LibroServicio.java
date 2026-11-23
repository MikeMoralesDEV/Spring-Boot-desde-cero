package com.example.pruebas.servicio;

import com.example.pruebas.modelo.Libro;
import com.example.pruebas.repositorio.LibroRepositorio;

/**
 * Servicio reducido para mostrar una prueba unitaria independiente de JPA.
 */
public class LibroServicio {

	private final LibroRepositorio libroRepositorio;

	public LibroServicio(LibroRepositorio libroRepositorio) {
		this.libroRepositorio = libroRepositorio;
	}

	public Libro registrar(Libro libro) {
		return libroRepositorio.save(libro);
	}
}
