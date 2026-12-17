package com.example.apirelacional.configuracion;

import com.example.apirelacional.modelo.Usuario;
import com.example.apirelacional.repositorio.UsuarioRepositorio;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.AccessDeniedHandler;

@Configuration
public class SeguridadConfig {
    // BCrypt permite guardar un hash y comparar después la contraseña presentada
    // sin guardar la contraseña en texto plano.
    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // Al iniciar sesión, Security llama a este servicio con el nombre recibido.
    // Recuperamos la cuenta y construimos un UserDetails para que Security compare
    // la contraseña presentada con el hash mediante el PasswordEncoder.
    // El UserDetails es independiente de la entidad; no devolvemos el hash al cliente.
    @Bean
    UserDetailsService usuarios(UsuarioRepositorio repositorio) {
        return nombre -> {
            Usuario usuario = repositorio.findByNombre(nombre)
                    .orElseThrow(() -> new UsernameNotFoundException("Usuario desconocido"));
            return User.withUsername(usuario.getNombre()).password(usuario.getHash())
                    .roles(usuario.getRol()).build();
        };
    }

    // CommandLineRunner se ejecuta al arrancar: crea solo las cuentas demo ausentes
    // y no modifica las contraseñas de las cuentas ya guardadas.
    @Bean
    CommandLineRunner cuentasDemo(UsuarioRepositorio repositorio, PasswordEncoder encoder) {
        return args -> {
            if (repositorio.findByNombre("lectora").isEmpty())
                repositorio.save(new Usuario("lectora", encoder.encode("lectora-demo"), "LECTOR"));
            if (repositorio.findByNombre("encargado").isEmpty())
                repositorio.save(new Usuario("encargado", encoder.encode("encargado-demo"), "ENCARGADO"));
        };
    }

    // Los filtros de Security se ejecutan antes de los controladores REST, por lo
    // que escribimos aquí su respuesta HTTP sin redirigir a una página HTML.
    private static void respuesta(HttpServletResponse respuesta, int estado, String mensaje) throws IOException {
        respuesta.setStatus(estado);
        respuesta.setContentType("application/json");
        respuesta.setCharacterEncoding("UTF-8");
        respuesta.getWriter().write("{\"mensaje\":\"" + mensaje + "\"}");
    }

    @Bean
    SecurityFilterChain seguridad(HttpSecurity http) throws Exception {
        // Esta cadena decide qué hacer con cada petición antes del controlador.
        // CSRF también puede rechazar antes de autorizar: usamos el mismo formato JSON.
        AccessDeniedHandler denegado = (peticion, respuesta, error) ->
                respuesta(respuesta, 403, "Acceso denegado o token CSRF inválido");
        http
            .authorizeHttpRequests(reglas -> reglas
                // Permite que Spring procese errores sin confundirlos con un login.
                .dispatcherTypeMatchers(jakarta.servlet.DispatcherType.ERROR).permitAll()
                // Se puede solicitar un token e intentar entrar sin haberse identificado.
                // permitAll no desactiva la comprobación CSRF para POST.
                .requestMatchers(HttpMethod.GET, "/api/csrf").permitAll()
                .requestMatchers(HttpMethod.POST, "/api/login", "/api/logout").permitAll()
                // Para leer basta con iniciar sesión. Estas reglas se evalúan en orden.
                .requestMatchers(HttpMethod.GET, "/api/animales", "/api/animales/**",
                        "/api/especies", "/api/especies/**").authenticated()
                // Las demás operaciones sobre recursos exigen el rol ENCARGADO.
                // hasRole añade internamente el prefijo ROLE_.
                .requestMatchers("/api/animales", "/api/animales/**",
                        "/api/especies", "/api/especies/**").hasRole("ENCARGADO")
                .anyRequest().authenticated())
            // Conservamos CSRF y su repositorio de sesión predeterminados.
            .exceptionHandling(errores -> errores
                // 401: falta autenticación. 403: permiso o token CSRF incorrecto.
                .authenticationEntryPoint((peticion, respuesta, error) ->
                        respuesta(respuesta, 401, "Autenticación requerida"))
                .accessDeniedHandler(denegado))
            // Sin caché de petición ni redirecciones a páginas HTML.
            .requestCache(cache -> cache.disable())
            // Un filtro procesa el POST con username y password de formulario.
            // Estos handlers devuelven JSON en lugar de redirigir como en Thymeleaf.
            .formLogin(login -> login.loginPage("/api/login").loginProcessingUrl("/api/login")
                .successHandler((peticion, respuesta, autenticacion) ->
                        respuesta(respuesta, 200, "Sesión iniciada"))
                .failureHandler((peticion, respuesta, error) ->
                        respuesta(respuesta, 401, "Credenciales incorrectas"))
                .permitAll())
            // Tras entrar cambia el id de sesión para evitar fijación de sesión.
            .sessionManagement(sesion -> sesion.sessionFixation(fijacion -> fijacion.changeSessionId()))
            // POST con CSRF: invalida la sesión y pide al cliente borrar la cookie.
            .logout(logout -> logout.logoutUrl("/api/logout").invalidateHttpSession(true)
                .clearAuthentication(true).deleteCookies("JSESSIONID")
                .logoutSuccessHandler((peticion, respuesta, autenticacion) ->
                        respuesta(respuesta, 200, "Sesión cerrada")));
        return http.build();
    }
}
