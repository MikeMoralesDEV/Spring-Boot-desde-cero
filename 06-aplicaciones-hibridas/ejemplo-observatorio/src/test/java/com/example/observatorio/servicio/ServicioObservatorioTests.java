package com.example.observatorio.servicio;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.observatorio.cliente.ClienteGitHub;
import com.example.observatorio.cliente.GitHubRepositorioRespuesta;
import com.example.observatorio.modelo.ProyectoObservado;
import com.example.observatorio.repositorio.ProyectoObservadoRepositorio;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Pruebas unitarias del mapeo externo/local y de los indicadores.
 *
 * Se sustituyen GitHub y MariaDB por dobles de prueba: estas pruebas verifican
 * las reglas del servicio sin requerir conexión a Internet ni base de datos.
 */
@ExtendWith(MockitoExtension.class)
class ServicioObservatorioTests {

    @Mock
    private ClienteGitHub clienteGitHub;

    @Mock
    private ProyectoObservadoRepositorio repositorio;

    @InjectMocks
    private ServicioObservatorio servicio;

    @Test
    void agrupaLosProyectosYCalculaIndicadoresPorLenguaje() {
        when(repositorio.findAll()).thenReturn(List.of(
                new ProyectoObservado(respuesta("spring/a", "Java", 100, 10)),
                new ProyectoObservado(respuesta("spring/b", "Java", 50, 5)),
                new ProyectoObservado(respuesta("apache/c", "Scala", 25, 2)),
                new ProyectoObservado(respuesta("sin/lenguaje", null, 10, 1))));

        List<ResumenLenguaje> resumen = servicio.resumirPorLenguaje();

        assertThat(resumen).containsExactly(
                new ResumenLenguaje("Java", 2, 150, 15),
                new ResumenLenguaje("Scala", 1, 25, 2),
                new ResumenLenguaje("Sin especificar", 1, 10, 1));
    }

    @Test
    void importaLosDatosYGuardaLaSeleccionLocal() {
        List<GitHubRepositorioRespuesta> recibidos = List.of(
                respuesta("spring/spring-boot", "Java", 1000, 100));
        when(clienteGitHub.consultarRepositorios()).thenReturn(recibidos);
        when(repositorio.findAll()).thenReturn(List.of());
        when(repositorio.saveAll(org.mockito.ArgumentMatchers.anyList()))
                .thenAnswer(invocacion -> invocacion.getArgument(0));

        List<ProyectoObservado> guardados = servicio.sincronizar();

        assertThat(guardados).hasSize(1);
        assertThat(guardados.getFirst().getNombreCompleto()).isEqualTo("spring/spring-boot");
        assertThat(guardados.getFirst().getEstrellas()).isEqualTo(1000);
        verify(clienteGitHub).consultarRepositorios();
        verify(repositorio).saveAll(org.mockito.ArgumentMatchers.anyList());
    }

    /**
     * Crea una respuesta externa pequeña para probar mapeo y agregación sin llamar
     * a GitHub.
     *
     * @param nombreCompleto identificador público del repositorio
     * @param lenguaje lenguaje principal, o null si la fuente no lo informa
     * @param estrellas cantidad de estrellas de prueba
     * @param bifurcaciones cantidad de forks de prueba
     * @return respuesta con datos controlados por la prueba
     */
    private GitHubRepositorioRespuesta respuesta(
            String nombreCompleto, String lenguaje, long estrellas, long bifurcaciones) {
        return new GitHubRepositorioRespuesta(
                nombreCompleto,
                "Descripción de prueba",
                lenguaje,
                estrellas,
                bifurcaciones,
                "https://github.com/" + nombreCompleto);
    }
}
