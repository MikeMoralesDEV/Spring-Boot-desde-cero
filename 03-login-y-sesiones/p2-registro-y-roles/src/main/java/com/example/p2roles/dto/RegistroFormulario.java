package com.example.p2roles.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

// DTO de entrada: solo contiene los datos que una persona puede enviar al registrarse.
// No usamos directamente la entidad Usuario ni incluimos id, hash o rol; así
// esos datos internos no se aceptan como campos del formulario.
public class RegistroFormulario {
	// @NotBlank rechaza null, vacío y texto compuesto solo por espacios.
	// @Pattern exige de 3 a 50 caracteres de los indicados; no modifica el texto.
	@NotBlank(message = "Escribe un nombre de usuario.")
	@Pattern(regexp = "[a-z0-9._-]{3,50}", message = "Usa de 3 a 50 letras minúsculas, números, puntos, guiones o guiones bajos.")
	private String nombreUsuario;

	// El nombre que se muestra puede contener espacios y no tiene por qué ser el
	// mismo que se usa para iniciar sesión. La entidad limita esta columna a 80.
	@NotBlank(message = "Escribe tu nombre visible.")
	@Size(max = 80, message = "El nombre visible no puede superar 80 caracteres.")
	private String nombreVisible;

	// @Size comprueba la longitud del texto. El límite adicional en bytes UTF-8
	// se comprueba en el controlador antes de pasarlo a BCrypt.
	@NotBlank(message = "Escribe una contraseña.")
	@Size(min = 10, max = 72, message = "La contraseña debe tener entre 10 y 72 caracteres.")
	private String contrasena;

	// Spring MVC usa estos getters y setters para enlazar los campos del formulario.
	public String getNombreUsuario() { return nombreUsuario; }
	public void setNombreUsuario(String nombreUsuario) { this.nombreUsuario = nombreUsuario; }
	public String getNombreVisible() { return nombreVisible; }
	public void setNombreVisible(String nombreVisible) { this.nombreVisible = nombreVisible; }
	public String getContrasena() { return contrasena; }
	public void setContrasena(String contrasena) { this.contrasena = contrasena; }
}
