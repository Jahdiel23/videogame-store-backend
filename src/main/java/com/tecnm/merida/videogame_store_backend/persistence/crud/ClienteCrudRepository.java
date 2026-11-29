package com.tecnm.merida.videogame_store_backend.persistence.crud;

import com.tecnm.merida.videogame_store_backend.persistence.entity.Cliente;
import org.springframework.data.repository.CrudRepository;

import java.util.Optional;

public interface ClienteCrudRepository extends CrudRepository<Cliente, String> {

    Optional<Cliente> findByCorreoElectronico(String correoElectronico);
    Optional<Cliente> findByCorreoElectronicoIgnoreCase(String correoElectronico);
    boolean existsByCorreoElectronicoIgnoreCaseAndIdNot(String correoElectronico, String id);

}
