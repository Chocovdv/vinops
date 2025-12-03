package com.vinops.inventario.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.vinops.inventario.entities.ConfigEmpaquetadoEntity;

public interface ConfigEmpaquetadoRepository
        extends JpaRepository<ConfigEmpaquetadoEntity, Long> {

    @Query("""
        select ce
        from ConfigEmpaquetadoEntity ce
        join ce.cajaMaterial cm
        join cm.bodega b
        where upper(b.slug) = upper(:slug)
        order by cm.nombre asc
        """)
    List<ConfigEmpaquetadoEntity> findAllByBodegaSlugIgnoreCase(
            @Param("slug") String slug);
}
