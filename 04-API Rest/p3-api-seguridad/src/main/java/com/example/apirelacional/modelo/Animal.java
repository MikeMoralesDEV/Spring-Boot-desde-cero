package com.example.apirelacional.modelo;

import jakarta.persistence.*;

@Entity
@Table(name = "animales")
public class Animal {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 80)
    private String nombre;
    @Column(nullable = false)
    private Integer edad;

    // Esta entidad es la dueña de la relación: su tabla guarda la clave ajena.
    // No hay cascade REMOVE: borrar una especie nunca debe borrar sus animales.
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "especie_id", nullable = false)
    private Especie especie;

    protected Animal() {}
    public Animal(String nombre, Integer edad, Especie especie) {
        actualizar(nombre, edad, especie);
    }
    public Long getId() { return id; }
    public String getNombre() { return nombre; }
    public Integer getEdad() { return edad; }
    public Especie getEspecie() { return especie; }
    public void actualizar(String nombre, Integer edad, Especie especie) {
        this.nombre = nombre;
        this.edad = edad;
        this.especie = especie;
    }
}
