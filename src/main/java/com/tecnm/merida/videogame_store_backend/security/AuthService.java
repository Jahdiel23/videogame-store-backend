package com.tecnm.merida.videogame_store_backend.security;

import com.tecnm.merida.videogame_store_backend.domain.exception.ApiException;
import com.tecnm.merida.videogame_store_backend.persistence.crud.ClienteCrudRepository;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import java.nio.charset.StandardCharsets;
@Service
public class AuthService {
    private final ClienteCrudRepository clients;
    private final PasswordEncoder encoder;
    private final JwtUtil jwt;
    public AuthService(ClienteCrudRepository clients, PasswordEncoder encoder, JwtUtil jwt) {
        this.clients = clients; this.encoder = encoder; this.jwt = jwt;
    }
    public String login(String email, String password) {
        if (email == null || email.isBlank() || password == null || password.isBlank())
            throw new ApiException(400, "Correo y contrasena son obligatorios.");
        if (email.length() > 100 || password.getBytes(StandardCharsets.UTF_8).length > 72)
            throw new ApiException(400, "Credenciales fuera de la longitud permitida.");
        var client = clients.findByCorreoElectronicoIgnoreCase(email.trim())
                .orElseThrow(() -> new BadCredentialsException("Credenciales incorrectas."));
        if (client.getPassword() == null || !encoder.matches(password, client.getPassword()))
            throw new BadCredentialsException("Credenciales incorrectas.");
        return jwt.generateToken(client.getId());
    }
}
