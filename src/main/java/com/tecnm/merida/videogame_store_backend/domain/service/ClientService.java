package com.tecnm.merida.videogame_store_backend.domain.service;

import com.tecnm.merida.videogame_store_backend.domain.Client;
import com.tecnm.merida.videogame_store_backend.domain.exception.ApiException;
import com.tecnm.merida.videogame_store_backend.domain.repository.ClientRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
@Service
@Transactional(readOnly = true)
public class ClientService {
    private final ClientRepository clients;
    private final PasswordEncoder encoder;
    public ClientService(ClientRepository clients, PasswordEncoder encoder) { this.clients = clients; this.encoder = encoder; }
    public List<Client> getAll() { return clients.getAll(); }
    private void id(String value) {
        if (value == null || !value.matches("[A-Za-z0-9_-]{1,20}")) throw new ApiException(400, "id admite de 1 a 20 letras, numeros, guiones o guiones bajos.");
    }
    public Optional<Client> getClient(String value) { id(value); return clients.getClient(value); }
    private void text(String value, int max, String field) {
        if (value == null || value.isBlank() || value.trim().length() > max)
            throw new ApiException(400, field + " es obligatorio y admite hasta " + max + " caracteres.");
    }
    private void validate(Client value, boolean creating) {
        if (value == null) throw new ApiException(400, "El cliente es obligatorio.");
        id(value.getId()); text(value.getNombre(), 40, "nombre"); text(value.getApellidos(), 100, "apellidos");
        String email = value.getCorreoElectronico();
        if (email == null || email.length() > 100 || !email.matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+"))
            throw new ApiException(400, "correoElectronico debe ser un correo valido de hasta 100 caracteres.");
        if (value.getDireccion() != null && value.getDireccion().length() > 80)
            throw new ApiException(400, "direccion admite hasta 80 caracteres.");
        if (value.getCelular() != null && (value.getCelular() < 0 || value.getCelular() > 9999999999L))
            throw new ApiException(400, "celular debe contener hasta 10 digitos.");
        value.setNombre(value.getNombre().trim()); value.setApellidos(value.getApellidos().trim());
        value.setCorreoElectronico(email.trim().toLowerCase(Locale.ROOT));
        if (clients.emailInUse(value.getCorreoElectronico(), value.getId())) throw new ApiException(409, "El correo ya esta registrado.");
        String password = value.getPassword();
        if (creating || password != null) {
            if (password == null || password.isBlank() || password.length() < 6
                    || password.getBytes(StandardCharsets.UTF_8).length > 72)
                throw new ApiException(400, "password requiere al menos 6 caracteres y hasta 72 bytes UTF-8.");
            value.setPassword(encoder.encode(password));
        }
    }
    @Transactional
    public Client save(Client value) {
        if (value == null) throw new ApiException(400, "El cliente es obligatorio.");
        id(value.getId());
        if (clients.getClient(value.getId()).isPresent()) throw new ApiException(409, "El id ya esta registrado.");
        validate(value, true); return clients.save(value);
    }
    @Transactional
    public Optional<Client> update(String clientId, Client value) {
        id(clientId);
        if (clients.getClient(clientId).isEmpty()) return Optional.empty();
        if (value == null) throw new ApiException(400, "El cliente es obligatorio.");
        if (value.getId() != null && !clientId.equals(value.getId())) throw new ApiException(400, "El id del cuerpo no coincide con la URL.");
        value.setId(clientId); validate(value, false); return Optional.of(clients.save(value));
    }
    @Transactional
    public boolean delete(String clientId) {
        id(clientId);
        if (clients.getClient(clientId).isEmpty()) return false;
        clients.delete(clientId); return true;
    }
}
