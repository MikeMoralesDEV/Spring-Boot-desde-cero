package com.example.observatorio.configuracion;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

/**
 * Configura el cliente HTTP que la aplicación usa para consultar GitHub.
 *
 * Un bean es un objeto que Spring crea y comparte con los componentes que lo
 * necesitan; así no construimos un cliente nuevo en cada petición.
 */
@Configuration
public class ClienteGitHubConfig {

    /**
     * Crea un cliente REST con una dirección base configurable y un identificador
     * de aplicación que GitHub puede ver en las peticiones.
     *
     * @param direccionBase dirección de la API de GitHub
     * @return cliente HTTP reutilizable
     */
    @Bean
    RestClient restClientGitHub(
            RestClient.Builder builder,
            @Value("${app.github.base-url}") String direccionBase) {
        return builder
                .baseUrl(direccionBase)
                .defaultHeader("Accept", "application/vnd.github+json")
                .defaultHeader("User-Agent", "spring-boot-desde-cero-observatorio")
                .build();
    }
}
