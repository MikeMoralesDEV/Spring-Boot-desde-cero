package com.example.primerapi.dto;

import com.example.primerapi.model.Animal;

// Este DTO define explícitamente qué datos devolvemos en JSON.
public record AnimalRespuesta(Long id, String nombre, String especie, Integer edad) {
    public static AnimalRespuesta desde(Animal animal) {
        return new AnimalRespuesta(animal.getId(), animal.getNombre(), animal.getEspecie(), animal.getEdad());
    }
}
