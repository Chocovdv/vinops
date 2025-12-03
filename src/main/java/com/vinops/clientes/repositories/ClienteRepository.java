package com.vinops.clientes.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.vinops.clientes.entities.ClienteEntity;

public interface ClienteRepository extends JpaRepository<ClienteEntity, Long> {

    // Todos los clientes (activos + inactivos) de una bodega
    List<ClienteEntity> findByBodega_Id(Long bodegaId);

    // Lista todos los clientes activos de una bodega concreta
    List<ClienteEntity> findByBodega_IdAndActivoTrue(Long bodegaId);

    // Busca un cliente por id y bodega
    Optional<ClienteEntity> findByIdAndBodega_Id(Long id, Long bodegaId);

    // Buscar por nombre (ignore case) dentro de una bodega
    Optional<ClienteEntity> findByBodega_IdAndNombreIgnoreCase(Long bodegaId, String nombre);
}
