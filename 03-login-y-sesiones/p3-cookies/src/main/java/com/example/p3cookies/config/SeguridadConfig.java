package com.example.p3cookies.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SeguridadConfig {
	@Bean
	SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
		// Este ejemplo aísla las cookies: no hay login y todas sus páginas son públicas.
		// Se mantiene CSRF activado para el formulario POST, igual que en P2.
		return http.authorizeHttpRequests(reglas -> reglas.anyRequest().permitAll()).build();
	}
}
