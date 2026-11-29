package com.tecnm.merida.videogame_store_backend.security;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;

@Component
public class JwtUtil {

    private final SecretKey signingKey;

    public JwtUtil(@Value("${app.jwt.secret}") String secret) {
        byte[] decoded;
        try { decoded = Decoders.BASE64.decode(secret); }
        catch (RuntimeException ex) { throw new IllegalArgumentException("JWT_SECRET debe ser una clave Base64 valida.", ex); }
        if (decoded.length < 32) throw new IllegalArgumentException("JWT_SECRET debe contener al menos 32 bytes despues de decodificar Base64.");
        this.signingKey = Keys.hmacShaKeyFor(decoded);
    }

    public String generateToken(String clientId) {
        Instant now = Instant.now();

        return Jwts.builder()
                .subject(clientId)
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plus(30, ChronoUnit.MINUTES)))
                .signWith(signingKey, Jwts.SIG.HS256)
                .compact();
    }

    public String extractClientId(String token) {
        return Jwts.parser()
                .verifyWith(signingKey)
                .build()
                .parseSignedClaims(token)
                .getPayload()
                .getSubject();
    }
}
