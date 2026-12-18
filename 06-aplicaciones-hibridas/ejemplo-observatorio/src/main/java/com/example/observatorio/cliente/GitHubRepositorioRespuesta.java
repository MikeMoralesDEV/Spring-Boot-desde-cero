package com.example.observatorio.cliente;

/**
 * Representa solo los campos de la respuesta JSON de GitHub que interesan a la
 * aplicación. Jackson convierte el JSON recibido en una instancia de este record.
 *
 * @param fullName propietario y nombre del repositorio
 * @param description breve descripción pública, que puede faltar
 * @param language lenguaje principal, que puede faltar
 * @param stargazersCount número de estrellas públicas
 * @param forksCount número de forks públicos
 * @param htmlUrl dirección web del repositorio
 */
public record GitHubRepositorioRespuesta(
        String fullName,
        String description,
        String language,
        long stargazersCount,
        long forksCount,
        String htmlUrl) {
}
