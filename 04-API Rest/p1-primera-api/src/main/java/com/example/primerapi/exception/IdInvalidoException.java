package com.example.primerapi.exception;

public class IdInvalidoException extends RuntimeException {
    public IdInvalidoException() {
        super("El id debe ser un entero positivo dentro del rango de Long");
    }
}
