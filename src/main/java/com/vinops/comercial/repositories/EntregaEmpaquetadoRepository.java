package com.vinops.comercial.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import com.vinops.comercial.entities.EntregaEmpaquetadoEntity;

public interface EntregaEmpaquetadoRepository extends JpaRepository<EntregaEmpaquetadoEntity, Long> {

    @EntityGraph(attributePaths = { "configEmpaquetado", "configEmpaquetado.cajaMaterial" })
    List<EntregaEmpaquetadoEntity> findByEntrega_Id(Long entregaId);

    @EntityGraph(attributePaths = { "configEmpaquetado", "configEmpaquetado.cajaMaterial" })
    Optional<EntregaEmpaquetadoEntity> findByIdAndEntrega_Id(Long id, Long entregaId);

    @EntityGraph(attributePaths = { "configEmpaquetado", "configEmpaquetado.cajaMaterial" })
    Optional<EntregaEmpaquetadoEntity> findByEntrega_IdAndConfigEmpaquetado_Id(Long entregaId, Long configEmpaquetadoId);
}
