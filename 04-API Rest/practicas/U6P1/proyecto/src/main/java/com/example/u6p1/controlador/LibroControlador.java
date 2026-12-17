package com.example.u6p1.controlador;

import com.example.u6p1.dto.LibroFormulario;
import com.example.u6p1.modelo.Libro;
import com.example.u6p1.servicio.LibroServicio;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class LibroControlador {
    private final LibroServicio servicio;

    public LibroControlador(LibroServicio servicio) {
        this.servicio = servicio;
    }

    @GetMapping("/")
    public String inicio() {
        return "redirect:/libros";
    }

    @GetMapping("/libros")
    public String listar(Model model) {
        model.addAttribute("libros", servicio.listar());
        return "lista";
    }

    @GetMapping("/libros/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("libroFormulario", new LibroFormulario());
        model.addAttribute("accion", "/libros");
        return "formulario";
    }

    @PostMapping("/libros")
    public String crear(@Valid @ModelAttribute LibroFormulario libroFormulario,
                        BindingResult errores, Model model) {
        if (errores.hasErrors()) {
            model.addAttribute("accion", "/libros");
            return "formulario";
        }
        servicio.crear(libroFormulario);
        return "redirect:/libros";
    }

    @GetMapping("/libros/{id}/editar")
    public String editar(@PathVariable Long id, Model model) {
        Libro libro = servicio.buscar(id);
        LibroFormulario formulario = new LibroFormulario();
        formulario.setTitulo(libro.getTitulo());
        formulario.setAutor(libro.getAutor());
        model.addAttribute("libroFormulario", formulario);
        model.addAttribute("accion", "/libros/" + id);
        return "formulario";
    }

    @PostMapping("/libros/{id}")
    public String actualizar(@PathVariable Long id, @Valid @ModelAttribute LibroFormulario libroFormulario,
                             BindingResult errores, Model model) {
        if (errores.hasErrors()) {
            model.addAttribute("accion", "/libros/" + id);
            return "formulario";
        }
        servicio.actualizar(id, libroFormulario);
        return "redirect:/libros";
    }

    @PostMapping("/libros/{id}/eliminar")
    public String eliminar(@PathVariable Long id) {
        servicio.eliminar(id);
        return "redirect:/libros";
    }
}
