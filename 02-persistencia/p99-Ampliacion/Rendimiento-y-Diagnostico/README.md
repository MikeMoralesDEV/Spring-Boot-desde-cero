# Rendimiento y diagnóstico de aplicaciones con persistencia

Guía de ampliación para aprender a observar cómo una aplicación consulta la base de datos, localizar problemas de rendimiento y decidir si una optimización está justificada.

**Idea principal:** primero mide y encuentra la causa; después cambia una cosa y vuelve a medir. No optimices por intuición ni añadas complejidad sin evidencia.

## Recorrido recomendado

1. Lee la [guía de rendimiento y diagnóstico](GUIA.md) en orden.
2. Usa la aplicación P3 o el proyecto de pruebas de persistencia para observar el SQL generado.
3. Prueba los ejemplos solo en una base local y con datos de práctica.

Este material es complementario. No presupone que tengas experiencia previa en monitorización ni requiere modificar P3.
