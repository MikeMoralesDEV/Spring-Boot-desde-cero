package com.example.p1usuarios.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.example.p1usuarios.modelo.Usuario;
import com.example.p1usuarios.repositorio.UsuarioRepositorio;

@Component
public class UsuarioDemoInicializador implements CommandLineRunner {

	private static final Logger log = LoggerFactory.getLogger(UsuarioDemoInicializador.class);
	private static final CuentaDemo[] CUENTAS_DEMO = {
			new CuentaDemo("alumno", "Ana López"),
			new CuentaDemo("alumno2", "Carlos Ruiz"),
			new CuentaDemo("docente", "Marta García")
	};

	private final UsuarioRepositorio usuarioRepositorio;
	private final PasswordEncoder passwordEncoder;
	private final String contrasenaDemo;

	public UsuarioDemoInicializador(
			UsuarioRepositorio usuarioRepositorio,
			PasswordEncoder passwordEncoder,
			@Value("${p1.usuario-demo.contrasena:p1-clave-demo}") String contrasenaDemo) {
		this.usuarioRepositorio = usuarioRepositorio;
		this.passwordEncoder = passwordEncoder;
		this.contrasenaDemo = contrasenaDemo;
	}

	// CommandLineRunner se ejecuta una vez al arrancar Spring Boot, después de preparar sus componentes.
	@Override
	public void run(String... args) {
		for (CuentaDemo cuenta : CUENTAS_DEMO) {
			if (usuarioRepositorio.existsByNombreUsuario(cuenta.nombreUsuario())) {
				log.info("La cuenta de demostración '{}' ya existe; no se modifica.", cuenta.nombreUsuario());
				continue;
			}

			// Codificamos antes de guardar: la contraseña original no se escribe en la base de datos.
			Usuario usuarioDemo = new Usuario(
					cuenta.nombreUsuario(),
					cuenta.nombreVisible(),
					passwordEncoder.encode(contrasenaDemo));
			usuarioRepositorio.save(usuarioDemo);
			log.info("Se ha creado la cuenta de demostración '{}'.", cuenta.nombreUsuario());
		}
	}

	// Datos mínimos para cada cuenta de ejemplo; todas comparten la contraseña de demostración.
	private record CuentaDemo(String nombreUsuario, String nombreVisible) {
	}
}
