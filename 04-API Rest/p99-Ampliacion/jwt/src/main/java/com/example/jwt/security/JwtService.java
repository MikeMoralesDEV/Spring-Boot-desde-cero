package com.example.jwt.security;

import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.JOSEObjectType;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jose.crypto.MACVerifier;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import java.nio.charset.StandardCharsets;
import java.text.ParseException;
import java.time.Instant;
import java.util.Date;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Service;

@Service
public class JwtService {
    private final byte[] secret;
    private final String issuer;
    private final long ttlSeconds;

    public JwtService(
            @Value("${app.jwt.secret}") String secret,
            @Value("${app.jwt.issuer}") String issuer,
            @Value("${app.jwt.ttl-seconds}") long ttlSeconds) {
        this.secret = secret.getBytes(StandardCharsets.UTF_8);
        if (this.secret.length < 32) {
            throw new IllegalStateException("JWT_SECRET debe tener al menos 32 bytes UTF-8 para HS256");
        }
        if (issuer.isBlank() || ttlSeconds < 1) {
            throw new IllegalStateException("El issuer no puede estar vacío y la caducidad debe ser positiva");
        }
        this.issuer = issuer;
        this.ttlSeconds = ttlSeconds;
    }

    public IssuedToken issue(Authentication authentication) {
        Instant now = Instant.now();
        List<String> roles = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                // Spring también puede añadir autoridades de autenticación; solo los ROLE_ son permisos.
                .filter(authority -> authority.startsWith("ROLE_"))
                .toList();
        if (roles.isEmpty()) {
            throw new IllegalStateException("El usuario autenticado no tiene ningún rol");
        }

        JWTClaimsSet claims = new JWTClaimsSet.Builder()
                .issuer(issuer)
                .subject(authentication.getName())
                .issueTime(Date.from(now))
                .expirationTime(Date.from(now.plusSeconds(ttlSeconds)))
                .claim("roles", roles)
                .build();

        try {
            SignedJWT token = new SignedJWT(
                    new JWSHeader.Builder(JWSAlgorithm.HS256).type(JOSEObjectType.JWT).build(),
                    claims);
            token.sign(new MACSigner(secret));
            return new IssuedToken(token.serialize(), ttlSeconds);
        } catch (JOSEException error) {
            throw new IllegalStateException("No se pudo firmar el token", error);
        }
    }

    public VerifiedToken verify(String compactToken) {
        try {
            SignedJWT token = SignedJWT.parse(compactToken);

            // Se permite un único algoritmo. El header no es de confianza hasta verificar la firma.
            if (!JWSAlgorithm.HS256.equals(token.getHeader().getAlgorithm())) {
                throw new InvalidTokenException();
            }
            if (!token.verify(new MACVerifier(secret))) {
                throw new InvalidTokenException();
            }

            // Solo después de comprobar la firma leemos y usamos los claims.
            JWTClaimsSet claims = token.getJWTClaimsSet();
            Date expiration = claims.getExpirationTime();
            String subject = claims.getSubject();
            List<String> roles = claims.getStringListClaim("roles");
            if (!issuer.equals(claims.getIssuer())
                    || expiration == null
                    || !expiration.toInstant().isAfter(Instant.now())
                    || subject == null
                    || subject.isBlank()
                    || roles == null
                    || roles.isEmpty()
                    || roles.stream().anyMatch(role -> role == null || !role.startsWith("ROLE_"))) {
                throw new InvalidTokenException();
            }
            return new VerifiedToken(subject, roles);
        } catch (ParseException | JOSEException error) {
            throw new InvalidTokenException();
        }
    }

    public record IssuedToken(String accessToken, long expiresIn) {}

    public record VerifiedToken(String subject, List<String> roles) {}

    public static class InvalidTokenException extends RuntimeException {
        public InvalidTokenException() {
            super("Token Bearer inválido");
        }
    }
}
