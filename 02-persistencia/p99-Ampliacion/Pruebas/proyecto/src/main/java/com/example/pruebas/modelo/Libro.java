package com.example.pruebas.modelo;

import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Entidad pequeña para que las pruebas se centren en JUnit y la persistencia.
 */
@Entity
@Table(name = "libro")
public class Libro {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false, unique = true, length = 120)
	private String titulo;

	@Column(nullable = false, length = 100)
	private String autor;

	@Column(nullable = false)
	private int paginas;

	@Column(nullable = false, precision = 7, scale = 2)
	private BigDecimal precio;

	protected Libro() {
		// JPA necesita un constructor sin argumentos para reconstruir entidades.
	}

	public Libro(String titulo, String autor, int paginas, BigDecimal precio) {
		this.titulo = titulo;
		this.autor = autor;
		this.paginas = paginas;
		this.precio = precio;
	}

	public Long getId() {
		return id;
	}

	public String getTitulo() {
		return titulo;
	}

	public String getAutor() {
		return autor;
	}

	public int getPaginas() {
		return paginas;
	}

	public BigDecimal getPrecio() {
		return precio;
	}
}
