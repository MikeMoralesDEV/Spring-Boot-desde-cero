package com.example.jwt.api;

import jakarta.validation.constraints.NotBlank;
import java.util.List;

public final class ApiDtos {
    private ApiDtos() {}

    public record LoginRequest(
            @NotBlank String username,
            @NotBlank String password) {}

    public record TokenResponse(String accessToken, String tokenType, long expiresIn) {}

    public record MessageResponse(String mensaje, String usuario, List<String> roles) {}

    public record ErrorResponse(String error) {}
}
