package com.example.p1usuarios.servicio;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.example.p1usuarios.repositorio.UsuarioRepositorio;
import com.example.p1usuarios.seguridad.UsuarioPrincipal;

@Service
public class ServicioUsuarios implements UserDetailsService {

	private final UsuarioRepositorio usuarioRepositorio;

	public ServicioUsuarios(UsuarioRepositorio usuarioRepositorio) {
		this.usuarioRepositorio = usuarioRepositorio;
	}

	// El filtro de login llama a este método para buscar por el nombre recibido en el formulario.
	@Override
	public UserDetails loadUserByUsername(String nombreUsuario) throws UsernameNotFoundException {
		return usuarioRepositorio.findByNombreUsuario(nombreUsuario)
				.map(UsuarioPrincipal::new)
				.orElseThrow(() -> new UsernameNotFoundException("No se encontró el usuario"));
	}
}
