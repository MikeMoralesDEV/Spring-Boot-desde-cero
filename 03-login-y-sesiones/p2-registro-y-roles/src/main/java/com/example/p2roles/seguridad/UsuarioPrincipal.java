package com.example.p2roles.seguridad;

import java.io.Serial;
import java.io.Serializable;
import java.util.Collection;
import java.util.List;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.CredentialsContainer;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import com.example.p2roles.modelo.Usuario;

// UserDetails es el contrato que Spring Security necesita para autenticar a una persona:
// pide el nombre, el hash de la contraseña, las autoridades y el estado de la cuenta.
// Esta clase adapta a ese contrato los datos que necesitamos de nuestro usuario.
// CredentialsContainer permite que Spring Security borre las credenciales del objeto
// después de comprobar el login, antes de conservar el principal en la sesión.
public class UsuarioPrincipal implements UserDetails, CredentialsContainer, Serializable {

	// Es como el número de versión del formato de un archivo: Java lo compara al
	// recuperar este objeto si se guardó en una sesión persistida. Usamos 1 porque
	// es nuestra primera versión. No identifica al usuario ni a la sesión.
	@Serial
	private static final long serialVersionUID = 1L;

	private final String nombreUsuario;
	private final String nombreVisible;
	private final String rol;
	private String contrasenaHash;

	public UsuarioPrincipal(Usuario usuario) {
		// Copiamos solo los datos que la seguridad y la vista necesitan; no guardamos la entidad JPA en la sesión.
		this.nombreUsuario = usuario.getNombreUsuario();
		this.nombreVisible = usuario.getNombreVisible();
		this.contrasenaHash = usuario.getContrasenaHash();
		// Copiamos el nombre del rol al principal: este objeto, no la entidad JPA,
		// se conserva en la sesión después de un login correcto.
		this.rol = usuario.getRol().name();
	}

	@Override
	public Collection<? extends GrantedAuthority> getAuthorities() {
		// Spring Security consulta las autoridades de la persona autenticada para
		// decidir si puede acceder. Convertimos ENCARGADO en ROLE_ENCARGADO:
		// hasRole("ENCARGADO") añade internamente el prefijo ROLE_ al comprobarlo.
		// Si se cambia el rol en BD, hay que volver a iniciar sesión para actualizar
		// este principal; el cambio no modifica automáticamente una sesión ya abierta.
		return List.of(new SimpleGrantedAuthority("ROLE_" + rol));
	}

	@Override
	public String getPassword() {
		return contrasenaHash;
	}

	// Tras autenticar, Spring Security llama a este método para quitar el hash del principal
	// antes de conservarlo en la sesión. El hash original sigue guardado en la base de datos.
	@Override
	public void eraseCredentials() {
		contrasenaHash = null;
	}

	@Override
	public String getUsername() {
		return nombreUsuario;
	}

	// Este dato adicional no es necesario para verificar el login; sirve para saludar en la página privada.
	public String getNombreVisible() {
		return nombreVisible;
	}

	@Override
	public boolean isAccountNonExpired() {
		return true;
	}

	@Override
	public boolean isAccountNonLocked() {
		return true;
	}

	@Override
	public boolean isCredentialsNonExpired() {
		return true;
	}

	@Override
	public boolean isEnabled() {
		return true;
	}
}
