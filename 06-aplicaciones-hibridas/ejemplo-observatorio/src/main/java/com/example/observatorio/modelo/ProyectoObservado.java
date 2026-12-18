package com.example.observatorio.modelo;

import com.example.observatorio.cliente.GitHubRepositorioRespuesta;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Registro propio que conserva una selección de los datos públicos recibidos de
 * GitHub. No es la entidad de GitHub: es el modelo local que esta aplicación ha
 * decidido guardar para generar su informe.
 */
@Entity
@Table(name = "proyectos_observados")
public class ProyectoObservado {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** El nombre completo identifica al repositorio de manera única. */
    @Column(name = "nombre_completo", nullable = false, unique = true, length = 200)
    private String nombreCompleto;

    @Column(length = 1000)
    private String descripcion;

    @Column(length = 100)
    private String lenguaje;

    @Column(nullable = false)
    private long estrellas;

    @Column(nullable = false)
    private long bifurcaciones;

    @Column(name = "url_publica", nullable = false, length = 500)
    private String url;

    /**
     * Constructor vacío requerido por JPA para reconstruir entidades desde la BD.
     * El constructor se deja protegido para que el resto del código use el método
     * de actualización, que centraliza el mapeo de los datos externos.
     */
    protected ProyectoObservado() {
    }

    /**
     * Construye un registro local a partir de los datos seleccionados de GitHub.
     *
     * @param respuesta datos públicos convertidos desde JSON
     */
    public ProyectoObservado(GitHubRepositorioRespuesta respuesta) {
        actualizarDesde(respuesta);
    }

    /**
     * Copia a este modelo local los campos externos que la aplicación utiliza.
     * Los campos internos de la respuesta de GitHub no se guardan automáticamente.
     *
     * @param respuesta datos recibidos de GitHub
     */
    public void actualizarDesde(GitHubRepositorioRespuesta respuesta) {
        nombreCompleto = respuesta.fullName();
        descripcion = respuesta.description();
        lenguaje = respuesta.language();
        estrellas = respuesta.stargazersCount();
        bifurcaciones = respuesta.forksCount();
        url = respuesta.htmlUrl();
    }

    /** Devuelve la clave primaria asignada por la base de datos. */
    public Long getId() {
        return id;
    }

    /** Devuelve el nombre externo que identifica de forma única el proyecto. */
    public String getNombreCompleto() {
        return nombreCompleto;
    }

    /** Devuelve la descripción seleccionada para la página, si existe. */
    public String getDescripcion() {
        return descripcion;
    }

    /** Devuelve el lenguaje principal informado por GitHub, si existe. */
    public String getLenguaje() {
        return lenguaje;
    }

    /** Devuelve el número de estrellas guardado en la última sincronización. */
    public long getEstrellas() {
        return estrellas;
    }

    /** Devuelve el número de forks guardado en la última sincronización. */
    public long getBifurcaciones() {
        return bifurcaciones;
    }

    /** Devuelve la URL pública usada como enlace al proyecto original. */
    public String getUrl() {
        return url;
    }
}
