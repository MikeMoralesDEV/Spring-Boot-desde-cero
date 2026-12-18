package com.example.observatorio.cliente;

import java.util.ArrayList;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

/**
 * Encapsula la comunicación HTTP con la API pública de GitHub.
 *
 * La lista de repositorios procede de la configuración del proyecto y no de la
 * petición del visitante; así el usuario no puede convertir este cliente en una
 * petición arbitraria a otra dirección de Internet.
 */
@Component
public class ClienteGitHub {

    private final RestClient cliente;
    private final List<String> repositoriosConfigurados;

    /**
     * Recibe el cliente configurado por Spring y la lista de repositorios a
     * consultar. Cada elemento debe tener formato propietario/nombre.
     *
     * @param cliente cliente HTTP para GitHub
     * @param repositorios nombres configurados en application.properties
     */
    public ClienteGitHub(
            RestClient cliente,
            @Value("${app.github.repositories}") String repositorios) {
        this.cliente = cliente;
        this.repositoriosConfigurados = List.of(repositorios.split(","))
                .stream()
                .map(String::strip)
                .filter(nombre -> !nombre.isEmpty())
                .toList();
    }

    /**
     * Consulta cada repositorio configurado y devuelve los datos recibidos.
     *
     * Se recuperan todos los resultados antes de que el servicio de dominio los
     * guarde; si GitHub falla, no se comienza una importación parcial.
     *
     * @return metadatos actuales de GitHub
     */
    public List<GitHubRepositorioRespuesta> consultarRepositorios() {
        List<GitHubRepositorioRespuesta> resultados = new ArrayList<>();

        for (String repositorio : repositoriosConfigurados) {
            String[] partes = repositorio.split("/", 2);
            if (partes.length != 2 || partes[0].isBlank() || partes[1].isBlank()) {
                throw new IllegalStateException(
                        "La configuración de repositorios de GitHub debe usar propietario/nombre.");
            }

            GitHubRepositorioRespuesta respuesta = cliente.get()
                    .uri("/repos/{propietario}/{nombre}", partes[0], partes[1])
                    .retrieve()
                    .body(GitHubRepositorioRespuesta.class);

            if (respuesta == null) {
                throw new IllegalStateException(
                        "GitHub devolvió una respuesta vacía para " + repositorio + ".");
            }
            resultados.add(respuesta);
        }

        return List.copyOf(resultados);
    }
}
