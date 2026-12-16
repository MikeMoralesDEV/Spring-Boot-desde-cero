package com.example.p2roles.servicio;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.example.p2roles.repositorio.UsuarioRepositorio;
import com.example.p2roles.seguridad.UsuarioPrincipal;
import com.example.p2roles.dto.RegistroFormulario;
import com.example.p2roles.modelo.Rol;
import com.example.p2roles.modelo.Usuario;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ServicioUsuarios implements UserDetailsService {

	private final UsuarioRepositorio usuarioRepositorio;
	private final PasswordEncoder passwordEncoder;

	public ServicioUsuarios(UsuarioRepositorio usuarioRepositorio, PasswordEncoder passwordEncoder) {
		this.usuarioRepositorio = usuarioRepositorio;
		this.passwordEncoder = passwordEncoder;
	}

	// El filtro de login llama a este método para buscar por el nombre recibido en el formulario.
	@Override
	public UserDetails loadUserByUsername(String nombreUsuario) throws UsernameNotFoundException {
		return usuarioRepositorio.findByNombreUsuario(nombreUsuario)
				.map(UsuarioPrincipal::new)
				.orElseThrow(() -> new UsernameNotFoundException("No se encontró el usuario"));
	}

	@Transactional(readOnly = true)
	public boolean existe(String nombreUsuario) {
		// Esta consulta permite avisar de un duplicado antes de intentar guardar.
		return usuarioRepositorio.existsByNombreUsuario(nombreUsuario);
	}

	// La inserción y su comprobación de integridad se realizan en una transacción.
	@Transactional
	public void registrar(RegistroFormulario formulario) {
		// El rol no se recibe del navegador: toda alta pública es de trabajador.
		// encode genera el hash BCrypt antes de construir la entidad; no guardamos
		// la contraseña original. El nombre visible se guarda sin espacios en los extremos.
		Usuario usuario = new Usuario(formulario.getNombreUsuario(), formulario.getNombreVisible().trim(),
				passwordEncoder.encode(formulario.getContrasena()), Rol.TRABAJADOR);
		// flush fuerza el envío a la BD dentro de esta operación para detectar
		// una infracción de unicidad y permitir que el controlador trate el duplicado.
		usuarioRepositorio.saveAndFlush(usuario);
	}
}
