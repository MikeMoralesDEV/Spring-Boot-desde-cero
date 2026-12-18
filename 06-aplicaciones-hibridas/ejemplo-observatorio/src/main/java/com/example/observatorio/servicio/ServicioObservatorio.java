package com.example.observatorio.servicio;

import com.example.observatorio.cliente.ClienteGitHub;
import com.example.observatorio.cliente.GitHubRepositorioRespuesta;
import com.example.observatorio.modelo.ProyectoObservado;
import com.example.observatorio.repositorio.ProyectoObservadoRepositorio;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Coordina la importación, persistencia y elaboración de indicadores.
 *
 * La consulta HTTP se completa antes de guardar nada. La escritura a MariaDB se
 * realiza mediante saveAll, que Spring Data ejecuta en una transacción, para no
 * mantener una transacción abierta mientras se espera a la red.
 */
@Service
public class ServicioObservatorio {

    private final ClienteGitHub clienteGitHub;
    private final ProyectoObservadoRepositorio repositorio;

    /**
     * Constructor usado por Spring para inyectar los colaboradores.
     *
     * @param clienteGitHub acceso al repositorio de datos externo
     * @param repositorio almacén local de la aplicación
     */
    public ServicioObservatorio(
            ClienteGitHub clienteGitHub,
            ProyectoObservadoRepositorio repositorio) {
        this.clienteGitHub = clienteGitHub;
        this.repositorio = repositorio;
    }

    /**
     * Recupera todos los datos externos, adapta los registros al modelo local y
     * los guarda en el almacén específico de esta aplicación.
     *
     * Los repositorios que ya existen se actualizan por nombre completo; no se
     * crea una fila nueva en cada sincronización.
     *
     * @return registros guardados
     */
    public List<ProyectoObservado> sincronizar() {
        List<GitHubRepositorioRespuesta> recibidos = clienteGitHub.consultarRepositorios();
        return guardarRecibidos(recibidos);
    }

    /**
     * Adapta y guarda los registros recibidos tras completar las llamadas HTTP.
     *
     * @param recibidos respuestas externas ya recuperadas
     * @return entidades persistidas
     */
    public List<ProyectoObservado> guardarRecibidos(
            List<GitHubRepositorioRespuesta> recibidos) {
        Map<String, ProyectoObservado> existentes = repositorio.findAll().stream()
                .collect(Collectors.toMap(
                        ProyectoObservado::getNombreCompleto,
                        Function.identity()));

        List<ProyectoObservado> paraGuardar = new ArrayList<>();
        for (GitHubRepositorioRespuesta respuesta : recibidos) {
            ProyectoObservado proyecto = existentes.get(respuesta.fullName());
            if (proyecto == null) {
                proyecto = new ProyectoObservado(respuesta);
            } else {
                proyecto.actualizarDesde(respuesta);
            }
            paraGuardar.add(proyecto);
        }

        return repositorio.saveAll(paraGuardar);
    }

    /**
     * Recupera las filas locales ordenadas por cantidad de estrellas.
     *
     * @return datos para la tabla HTML
     */
    @Transactional(readOnly = true)
    public List<ProyectoObservado> listarProyectos() {
        return repositorio.findAllByOrderByEstrellasDesc();
    }

    /**
     * Agrupa los registros guardados y calcula indicadores sencillos para el
     * dashboard. Los repositorios sin lenguaje principal se cuentan en un grupo
     * explícito, en lugar de perderse en un valor nulo.
     *
     * Este procesamiento en memoria es apropiado para la pequeña lista de la
     * demostración, no para millones de filas.
     *
     * @return métricas ordenadas por estrellas descendentes
     */
    @Transactional(readOnly = true)
    public List<ResumenLenguaje> resumirPorLenguaje() {
        Map<String, List<ProyectoObservado>> grupos = repositorio.findAll().stream()
                .collect(Collectors.groupingBy(
                        proyecto -> proyecto.getLenguaje() == null
                                || proyecto.getLenguaje().isBlank()
                                ? "Sin especificar"
                                : proyecto.getLenguaje()));

        Map<String, ResumenLenguaje> resumen = new LinkedHashMap<>();
        grupos.forEach((lenguaje, proyectos) -> resumen.put(
                lenguaje,
                new ResumenLenguaje(
                        lenguaje,
                        proyectos.size(),
                        proyectos.stream().mapToLong(ProyectoObservado::getEstrellas).sum(),
                        proyectos.stream().mapToLong(ProyectoObservado::getBifurcaciones).sum())));

        return resumen.values().stream()
                .sorted(Comparator.comparingLong(ResumenLenguaje::estrellas).reversed())
                .toList();
    }
}
