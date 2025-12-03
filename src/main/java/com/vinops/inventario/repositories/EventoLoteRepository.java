package com.vinops.inventario.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.vinops.inventario.entities.EventoLoteEntity;

public interface EventoLoteRepository extends JpaRepository<EventoLoteEntity, Long> {

    // Todos los eventos de un lote concreto
    List<EventoLoteEntity> findByLote_Id(Long loteId);

    // Saber si un lote tiene AL MENOS un evento asociado
    boolean existsByLote_Id(Long loteId);
}
