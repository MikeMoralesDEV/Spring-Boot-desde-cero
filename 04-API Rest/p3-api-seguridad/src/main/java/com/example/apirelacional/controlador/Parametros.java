package com.example.apirelacional.controlador;

import java.util.Set;
import org.springframework.data.domain.*;
import org.springframework.http.HttpStatus;
import com.example.apirelacional.excepcion.ErrorApi.Problema;

public final class Parametros {
    private Parametros() {}
    public static long id(String texto) {
        try {
            if (!texto.matches("[0-9]+")) throw new NumberFormatException();
            long numero = Long.parseLong(texto);
            if (numero <= 0) throw new NumberFormatException();
            return numero;
        } catch (NumberFormatException ex) {
            throw new Problema(HttpStatus.BAD_REQUEST, "El id debe ser un entero positivo válido");
        }
    }
    private static int entero(String valor, int min, int max, String nombre) {
        try {
            if (!valor.matches("[0-9]+")) throw new NumberFormatException();
            int n = Integer.parseInt(valor);
            if (n < min || n > max) throw new NumberFormatException();
            return n;
        } catch (NumberFormatException ex) {
            throw new Problema(HttpStatus.BAD_REQUEST, nombre + " debe estar entre " + min + " y " + max);
        }
    }
    public static String nombre(String nombre) {
        if (nombre == null) return null;
        if (nombre.isBlank() || nombre.length() > 80)
            throw new Problema(HttpStatus.BAD_REQUEST, "nombre debe tener entre 1 y 80 caracteres no vacíos");
        return nombre.trim();
    }
    public static Pageable pagina(String pagina, String tamano, String ordenar, String direccion, Set<String> campos) {
        int p = entero(pagina, 0, 1000000, "pagina");
        int t = entero(tamano, 1, 100, "tamano");
        if (!campos.contains(ordenar))
            throw new Problema(HttpStatus.BAD_REQUEST, "Campo de ordenación no permitido");
        Sort.Direction dir;
        if ("asc".equalsIgnoreCase(direccion)) dir = Sort.Direction.ASC;
        else if ("desc".equalsIgnoreCase(direccion)) dir = Sort.Direction.DESC;
        else throw new Problema(HttpStatus.BAD_REQUEST, "direccion debe ser asc o desc");
        // El id desempata nombres o edades iguales y mantiene el orden estable.
        Sort orden = Sort.by(dir, ordenar);
        if (!ordenar.equals("id")) orden = orden.and(Sort.by(Sort.Direction.ASC, "id"));
        return PageRequest.of(p, t, orden);
    }
}
