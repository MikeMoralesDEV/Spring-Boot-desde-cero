package com.example.p2roles.modelo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;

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

	// STRING guarda nombres como "ENCARGADO" en vez de la posición del enum.
	// Si cambiamos el orden de Rol, los valores guardados siguen significando lo mismo.
	// nullable=false exige que cada cuenta tenga rol, también las cuentas de prueba.
	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20)
	private Rol rol;

	// JPA necesita un constructor sin argumentos para reconstruir objetos desde las filas de la tabla.
	protected Usuario() {
	}

	public Usuario(String nombreUsuario, String nombreVisible, String contrasenaHash, Rol rol) {
		this.nombreUsuario = nombreUsuario;
		this.nombreVisible = nombreVisible;
		this.contrasenaHash = contrasenaHash;
		this.rol = rol;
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

	public Rol getRol() {
		return rol;
	}
}
