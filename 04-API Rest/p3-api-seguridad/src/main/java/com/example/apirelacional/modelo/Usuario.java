package com.example.apirelacional.modelo;

import jakarta.persistence.*;

@Entity
@Table(name = "usuarios_api")
public class Usuario {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true, length = 50)
    private String nombre;
    @Column(nullable = false, length = 100)
    private String hash;
    @Column(nullable = false, length = 30)
    private String rol;

    protected Usuario() {}

    public Usuario(String nombre, String hash, String rol) {
        this.nombre = nombre;
        this.hash = hash;
        this.rol = rol;
    }

    public String getNombre() { return nombre; }
    public String getHash() { return hash; }
    public String getRol() { return rol; }
}
