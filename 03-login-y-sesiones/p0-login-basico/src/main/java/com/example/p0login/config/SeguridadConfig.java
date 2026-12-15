package com.example.p0login.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SeguridadConfig {

	// Spring Security usa este codificador tanto al guardar contraseñas como al verificarlas.
	// BCrypt genera un hash e incorpora datos aleatorios para que la misma contraseña
	// no produzca siempre el mismo resultado. No cifra la contraseña ni permite recuperarla.
	// Argon2id es una alternativa moderna recomendada para sistemas nuevos. Elegimos BCrypt
	// aquí porque está muy extendido, Spring lo incluye sin dependencias extra y permite
	// centrarnos en el flujo de autenticación; P1 mantiene el mismo encoder que P0.
	@Bean
	PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}

	// Proporciona el usuario de demostración sin consultar una base de datos.
	// Se codifica la contraseña aquí para que la aplicación la compare con BCrypt al iniciar sesión.
	@Bean
	UserDetailsService userDetailsService(PasswordEncoder passwordEncoder) {
		UserDetails usuario = User.withUsername("alumno")
				.password(passwordEncoder.encode("p0-clave-demo"))
				// La autoridad identifica al usuario; en P0 no se usa para restringir rutas por roles.
				.authorities("USUARIO")
				.build();
		return new InMemoryUserDetailsManager(usuario);
	}

	// Define las reglas HTTP que Spring Security aplica antes de que la petición llegue al controlador.
	@Bean
	SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
		http
				.authorizeHttpRequests(autorizacion -> autorizacion
						// Las páginas públicas y sus estilos deben cargar incluso antes del login.
						// permitAll permite llegar a la pantalla; no procesa las credenciales del formulario.
						.requestMatchers("/", "/login", "/error", "/css/**").permitAll()
						// Cualquier otra ruta, incluida /privado, requiere una sesión autenticada.
						.anyRequest().authenticated())
				.formLogin(formulario -> formulario
						// Indica qué GET muestra el formulario. El POST /login lo intercepta
						// un filtro de Spring Security antes de que llegue a un controlador.
						.loginPage("/login")
						.permitAll())
				.logout(cierre -> cierre
						// Spring Security procesa el POST /logout e invalida la autenticación de la sesión.
						.logoutSuccessUrl("/login?logout")
						.permitAll());

		// Conserva las protecciones por defecto, incluida la protección CSRF para formularios.
		return http.build();
	}
}
