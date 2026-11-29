package com.tecnm.merida.videogame_store_backend.web.controller;

import com.tecnm.merida.videogame_store_backend.domain.Client;
import com.tecnm.merida.videogame_store_backend.domain.service.ClientService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.net.URI;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/clients")
@Tag(name = "Clients", description = "Clientes registrados; las contrasenas nunca se devuelven")
@SecurityRequirement(name = "bearerAuth")
@ApiResponse(responseCode = "400", description = "Datos invalidos")
@ApiResponse(responseCode = "401", description = "Token ausente, invalido o expirado")
@ApiResponse(responseCode = "403", description = "Acceso denegado")
@ApiResponse(responseCode = "409", description = "Conflicto de integridad o datos duplicados")
public class ClientController {

    private final ClientService clientService;

    public ClientController(ClientService clientService) {
        this.clientService = clientService;
    }

    @GetMapping
    @Operation(summary = "Listar clientes")
    @ApiResponse(responseCode = "200", description = "Lista de clientes")
    public ResponseEntity<List<Client>> getAll() {
        return ResponseEntity.ok(clientService.getAll());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consultar cliente por id")
    @ApiResponse(responseCode = "200", description = "Cliente encontrado")
    @ApiResponse(responseCode = "404", description = "Cliente no encontrado")
    public ResponseEntity<Client> getClient(@Parameter(description = "ID del cliente", example = "2", required = true) @PathVariable("id") String clientId) {
        return clientService.getClient(clientId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @Operation(summary = "Registrar cliente", description = "Requiere autenticacion. La contrasena se cifra con BCrypt.",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(required = true,
                    content = @Content(mediaType = "application/json", examples = @ExampleObject(name = "clientExample", value = """
                    {"id":"cliente4","nombre":"Ana","apellidos":"Lopez","celular":9994444444,"direccion":"Merida","correoElectronico":"ana@example.com","password":"Cliente123"}
                    """))))
    @ApiResponse(responseCode = "201", description = "Cliente creado")
    public ResponseEntity<Client> save(@RequestBody Client client) {
        Client saved = clientService.save(client);
        return ResponseEntity.created(URI.create("/clients/" + saved.getId())).body(saved);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar cliente", description = "Si se omite password se conserva la contrasena actual.",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(required = true,
                    content = @Content(mediaType = "application/json", examples = @ExampleObject(name = "clientUpdateExample", value = """
                    {"nombre":"Ana","apellidos":"Lopez","celular":9994444444,"direccion":"Merida","correoElectronico":"ana@example.com"}
                    """))))
    @ApiResponse(responseCode = "200", description = "Cliente actualizado")
    @ApiResponse(responseCode = "404", description = "Cliente no encontrado")
    public ResponseEntity<Client> update(
            @Parameter(description = "ID del cliente", example = "2", required = true) @PathVariable("id") String clientId,
            @RequestBody Client client) {
        return clientService.update(clientId, client)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar cliente")
    @ApiResponse(responseCode = "204", description = "Cliente eliminado")
    @ApiResponse(responseCode = "404", description = "Cliente no encontrado")
    public ResponseEntity<Void> delete(@Parameter(description = "ID del cliente", example = "2", required = true) @PathVariable("id") String clientId) {
        if (clientService.delete(clientId)) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}