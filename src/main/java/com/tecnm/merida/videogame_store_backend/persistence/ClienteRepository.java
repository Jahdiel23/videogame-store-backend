package com.tecnm.merida.videogame_store_backend.persistence;

import com.tecnm.merida.videogame_store_backend.domain.Client;
import com.tecnm.merida.videogame_store_backend.domain.repository.ClientRepository;
import com.tecnm.merida.videogame_store_backend.persistence.crud.ClienteCrudRepository;
import com.tecnm.merida.videogame_store_backend.persistence.entity.Cliente;
import com.tecnm.merida.videogame_store_backend.persistence.mapper.ClientMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class ClienteRepository implements ClientRepository {

    private final ClienteCrudRepository clienteCrudRepository;
    private final ClientMapper mapper;

    public ClienteRepository(ClienteCrudRepository clienteCrudRepository, ClientMapper mapper) {
        this.clienteCrudRepository = clienteCrudRepository;
        this.mapper = mapper;
    }

    @Override
    public List<Client> getAll() {
        List<Cliente> clientes = (List<Cliente>) clienteCrudRepository.findAll();
        return clientes.stream().map(mapper::toClient).toList();
    }

    @Override
    public Optional<Client> getClient(String clientId) {
        return clienteCrudRepository.findById(clientId).map(mapper::toClient);
    }

    @Override
    public Client save(Client client) {
        Cliente cliente = clienteCrudRepository.findById(client.getId()).orElseGet(Cliente::new);
        cliente.setId(client.getId());
        cliente.setNombre(client.getNombre()); cliente.setApellidos(client.getApellidos());
        cliente.setCelular(client.getCelular()); cliente.setDireccion(client.getDireccion());
        cliente.setCorreoElectronico(client.getCorreoElectronico());
        // Preserve the stored hash when PUT omits the password.
        if (client.getPassword() != null) cliente.setPassword(client.getPassword());
        return mapper.toClient(clienteCrudRepository.save(cliente));
    }

    @Override
    public void delete(String clientId) {
        clienteCrudRepository.deleteById(clientId);
    }
    @Override
    public boolean emailInUse(String email, String excludedId) {
        return clienteCrudRepository.existsByCorreoElectronicoIgnoreCaseAndIdNot(email, excludedId);
    }
}
