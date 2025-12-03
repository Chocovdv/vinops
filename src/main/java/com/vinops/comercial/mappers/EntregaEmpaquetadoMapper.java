package com.vinops.comercial.mappers;

import java.util.List;

import com.vinops.comercial.dto.EntregaEmpaquetadoDto;
import com.vinops.comercial.entities.EntregaEmpaquetadoEntity;
import com.vinops.inventario.entities.ConfigEmpaquetadoEntity;
import com.vinops.inventario.entities.ProductoEntity;

public final class EntregaEmpaquetadoMapper {

    private EntregaEmpaquetadoMapper() {}

    public static EntregaEmpaquetadoDto toDto(EntregaEmpaquetadoEntity entity) {
        if (entity == null) {
            return null;
        }

        ConfigEmpaquetadoEntity config = entity.getConfigEmpaquetado();
        ProductoEntity caja = (config != null) ? config.getCajaMaterial() : null;

        Long configId = (config != null) ? config.getId() : null;
        Long cajaId = (caja != null) ? caja.getId() : null;
        String cajaNombre = (caja != null) ? caja.getNombre() : null;
        Integer botellasPorCaja = (config != null) ? config.getBotellasPorCaja() : null;

        return new EntregaEmpaquetadoDto(
                entity.getId(),
                configId,
                cajaId,
                cajaNombre,
                botellasPorCaja,
                entity.getCantidadCajas()
        );
    }

    public static List<EntregaEmpaquetadoDto> toDtoList(List<EntregaEmpaquetadoEntity> entities) {
        if (entities == null) return List.of();
        return entities.stream()
                .map(EntregaEmpaquetadoMapper::toDto)
                .toList();
    }
}
