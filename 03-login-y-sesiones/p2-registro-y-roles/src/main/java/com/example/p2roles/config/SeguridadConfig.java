package com.example.p2roles.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SeguridadConfig {

	// Este mismo codificador protege las contraseñas al guardarlas y permite verificarlas al iniciar sesión.
	// BCrypt produce un hash; no cifra la contraseña ni permite recuperar su valor original.
	// Argon2id es una alternativa moderna recomendada para sistemas nuevos. Mantenemos BCrypt,
	// muy extendido y disponible en Spring sin dependencias extra, para continuar P0 sin
	// añadir configuración nueva de memoria y tiempo para un algoritmo distinto.
	@Bean
	PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}

	// Spring Security aplica estas reglas antes de que las peticiones lleguen a los controladores MVC.
	@Bean
	SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
		http
				.authorizeHttpRequests(autorizacion -> autorizacion
						// Las páginas públicas y sus estilos deben cargar incluso antes del login.
						.requestMatchers("/", "/login", "/registro", "/error", "/css/**").permitAll()
						// Las reglas se evalúan en orden: protegemos esta ruta y sus
						// subrutas ANTES de la regla general anyRequest().authenticated().
						// hasRole añade ROLE_: exige la autoridad ROLE_ENCARGADO.
						// Sin login se redirige a /login; un trabajador recibe HTTP 403.
						.requestMatchers("/encargado", "/encargado/**").hasRole("ENCARGADO")
						// Las demás páginas, incluida /privado, requieren una sesión autenticada.
						.anyRequest().authenticated())
				.formLogin(formulario -> formulario
						// GET /login muestra nuestra plantilla; el filtro de Spring Security procesa POST /login.
						.loginPage("/login")
						// Si el usuario llegó desde /privado, vuelve allí; si abrió /login directamente,
						// entra en la zona privada al autenticarse.
						.defaultSuccessUrl("/privado")
						.permitAll())
				.logout(cierre -> cierre
						// El filtro de Spring Security procesa POST /logout e invalida la autenticación.
						.logoutSuccessUrl("/login?logout")
						.permitAll());

		// Se conservan las protecciones por defecto, incluida la protección CSRF de los formularios.
		return http.build();
	}
}
