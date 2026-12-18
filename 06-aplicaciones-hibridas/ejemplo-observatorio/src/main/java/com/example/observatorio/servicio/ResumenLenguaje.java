package com.example.observatorio.servicio;

/**
 * Resultado agregado para una fila del informe de indicadores.
 *
 * @param lenguaje lenguaje principal o etiqueta de valor ausente
 * @param cantidad cantidad de proyectos del grupo
 * @param estrellas suma de estrellas del grupo
 * @param bifurcaciones suma de forks del grupo
 */
public record ResumenLenguaje(String lenguaje, long cantidad, long estrellas, long bifurcaciones) {
}
