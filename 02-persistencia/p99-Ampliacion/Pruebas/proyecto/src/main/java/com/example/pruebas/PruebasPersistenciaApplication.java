package com.example.pruebas;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Arranque mínimo para que Spring Boot descubra las entidades y repositorios.
 * Las pruebas de repositorio preparan su propio contexto con H2.
 */
@SpringBootApplication
public class PruebasPersistenciaApplication {

	public static void main(String[] args) {
		SpringApplication.run(PruebasPersistenciaApplication.class, args);
	}
}
