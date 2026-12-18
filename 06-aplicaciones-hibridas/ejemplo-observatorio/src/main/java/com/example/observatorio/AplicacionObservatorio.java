package com.example.observatorio;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Punto de entrada del ejemplo.
 *
 * Spring Boot configura el servidor web y busca los controladores, servicios y
 * repositorios dentro de este paquete y sus subpaquetes.
 */
@SpringBootApplication
public class AplicacionObservatorio {

    /**
     * Arranca la aplicación y deja el servidor escuchando peticiones HTTP.
     *
     * @param args argumentos opcionales de arranque
     */
    public static void main(String[] args) {
        SpringApplication.run(AplicacionObservatorio.class, args);
    }
}
