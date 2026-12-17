package com.example.u6p1.servicio;

import com.example.u6p1.dto.LibroFormulario;
import com.example.u6p1.modelo.Libro;
import com.example.u6p1.repositorio.LibroRepositorio;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class LibroServicio {
    private final LibroRepositorio repositorio;

    public LibroServicio(LibroRepositorio repositorio) {
        this.repositorio = repositorio;
    }

    @Transactional(readOnly = true)
    public List<Libro> listar() {
        return repositorio.findAll();
    }

    @Transactional(readOnly = true)
    public Libro buscar(Long id) {
        return repositorio.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Libro no encontrado"));
    }

    @Transactional
    public void crear(LibroFormulario formulario) {
        Libro libro = new Libro();
        copiar(formulario, libro);
        repositorio.save(libro);
    }

    @Transactional
    public void actualizar(Long id, LibroFormulario formulario) {
        Libro libro = buscar(id);
        copiar(formulario, libro);
        repositorio.save(libro);
    }

    @Transactional
    public void eliminar(Long id) {
        repositorio.delete(buscar(id));
    }

    private void copiar(LibroFormulario formulario, Libro libro) {
        libro.setTitulo(formulario.getTitulo());
        libro.setAutor(formulario.getAutor());
    }
}
