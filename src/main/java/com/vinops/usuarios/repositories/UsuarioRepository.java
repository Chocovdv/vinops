package com.vinops.usuarios.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import com.vinops.usuarios.entities.UsuarioEntity;

public interface UsuarioRepository extends JpaRepository<UsuarioEntity, Long> {

    // También necesitamos la bodega aquí porque luego la usamos
    @EntityGraph(attributePaths = "bodega")
    Optional<UsuarioEntity> findByUsernameIgnoreCaseAndActivoTrue(String username);

    //Nuevos métodos para administración
    @EntityGraph(attributePaths = "bodega")
    List<UsuarioEntity> findByBodega_SlugIgnoreCase(String slugBodega);

    @EntityGraph(attributePaths = "bodega")
    Optional<UsuarioEntity> findByIdAndBodega_SlugIgnoreCase(Long id, String slugBodega);

    boolean existsByUsernameIgnoreCase(String username);
}
