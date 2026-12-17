package com.example.jwt.api;

import com.example.jwt.security.JwtService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

// Como en P1, las respuestas de este controlador son datos JSON, no vistas.
@RestController
@RequestMapping("/api")
public class AuthController {
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthController(AuthenticationManager authenticationManager, JwtService jwtService) {
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    // Esta petición es pública: recibe credenciales en el cuerpo JSON.
    // @Valid comprueba que los campos obligatorios no estén vacíos.
    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody ApiDtos.LoginRequest request) {
        try {
            // AuthenticationManager busca al usuario y compara la contraseña con BCrypt.
            // Esta autenticación aún no es un JWT ni se guarda en una sesión HTTP.
            Authentication authenticated = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.username(), request.password()));
            // Solo tras verificar las credenciales se firma y devuelve un token.
            JwtService.IssuedToken token = jwtService.issue(authenticated);
            return ResponseEntity.ok(new ApiDtos.TokenResponse(
                    token.accessToken(), "Bearer", token.expiresIn()));
        } catch (AuthenticationException error) {
            // Nunca devolvemos la contraseña ni indicamos qué dato concreto falló.
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new ApiDtos.ErrorResponse("Usuario o contraseña incorrectos"));
        }
    }
}
