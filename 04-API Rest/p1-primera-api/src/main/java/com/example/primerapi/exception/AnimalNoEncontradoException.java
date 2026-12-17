package com.example.primerapi.exception;

public class AnimalNoEncontradoException extends RuntimeException {
    public AnimalNoEncontradoException(long id) {
        super("No existe un animal con id " + id);
    }
}
