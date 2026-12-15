package com.example.p1usuarios.modelo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "usuarios")
public class Usuario {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "nombre_usuario", nullable = false, unique = true, length = 50)
	private String nombreUsuario;

	@Column(name = "nombre_visible", nullable = false, length = 80)
	private String nombreVisible;

	// Aquí se guarda el hash BCrypt, nunca la contraseña escrita en el formulario.
	@Column(name = "contrasena_hash", nullable = false, length = 100)
	private String contrasenaHash;

	// JPA necesita un constructor sin argumentos para reconstruir objetos desde las filas de la tabla.
	protected Usuario() {
	}

	public Usuario(String nombreUsuario, String nombreVisible, String contrasenaHash) {
		this.nombreUsuario = nombreUsuario;
		this.nombreVisible = nombreVisible;
		this.contrasenaHash = contrasenaHash;
	}

	public Long getId() {
		return id;
	}

	public String getNombreUsuario() {
		return nombreUsuario;
	}

	public String getNombreVisible() {
		return nombreVisible;
	}

	public String getContrasenaHash() {
		return contrasenaHash;
	}
}
