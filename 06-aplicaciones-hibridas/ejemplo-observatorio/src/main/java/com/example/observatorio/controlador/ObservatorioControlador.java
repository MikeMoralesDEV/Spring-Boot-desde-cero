package com.example.observatorio.controlador;

import com.example.observatorio.servicio.ResumenLenguaje;
import com.example.observatorio.servicio.ServicioObservatorio;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.client.RestClientException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Controlador MVC que prepara el modelo para Thymeleaf y recibe la acción de
 * sincronización del usuario.
 */
@Controller
public class ObservatorioControlador {

    private static final Logger log = LoggerFactory.getLogger(ObservatorioControlador.class);

    private final ServicioObservatorio servicio;

    /**
     * Constructor usado por Spring para proporcionar el servicio de aplicación.
     *
     * @param servicio acceso a importación, datos locales e indicadores
     */
    public ObservatorioControlador(ServicioObservatorio servicio) {
        this.servicio = servicio;
    }

    /**
     * Muestra los datos persistidos y sus agregados. Thymeleaf utiliza los
     * atributos del modelo para generar la respuesta HTML en el servidor.
     *
     * @param model datos que la vista necesita para construir la página
     * @return nombre de la plantilla
     */
    @GetMapping("/")
    public String inicio(Model model) {
        List<ResumenLenguaje> resumen = servicio.resumirPorLenguaje();
        model.addAttribute("proyectos", servicio.listarProyectos());
        model.addAttribute("resumen", resumen);
        model.addAttribute("etiquetas", resumen.stream()
                .map(ResumenLenguaje::lenguaje)
                .toList());
        model.addAttribute("estrellas", resumen.stream()
                .map(ResumenLenguaje::estrellas)
                .toList());
        return "observatorio";
    }

    /**
     * Actualiza los datos externos y vuelve a la página mediante el patrón
     * Post/Redirect/Get para que recargar el navegador no repita la importación.
     *
     * @param atributos mensajes temporales mostrados tras la redirección
     * @return redirección a la página principal
     */
    @PostMapping("/sincronizar")
    public String sincronizar(RedirectAttributes atributos) {
        try {
            int cantidad = servicio.sincronizar().size();
            atributos.addFlashAttribute(
                    "mensaje", "Sincronización completada: " + cantidad + " proyectos guardados.");
        } catch (RestClientException excepcion) {
            log.warn("No se pudo completar la consulta a la API de GitHub.", excepcion);
            atributos.addFlashAttribute(
                    "error",
                    "No se pudo consultar GitHub. Comprueba la conexión, los nombres configurados y el límite de peticiones.");
        }
        return "redirect:/";
    }
}
