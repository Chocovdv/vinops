package com.vinops.inventario.mappers;

import org.springframework.stereotype.Component;

import com.vinops.inventario.dto.ConfigEmpaquetadoDto;
import com.vinops.inventario.entities.ConfigEmpaquetadoEntity;
import com.vinops.inventario.entities.ProductoEntity;

@Component
public class ConfigEmpaquetadoMapper {

    public ConfigEmpaquetadoDto toDto(ConfigEmpaquetadoEntity entity) {
        if (entity == null) {
            return null;
        }
        ConfigEmpaquetadoDto dto = new ConfigEmpaquetadoDto();
        dto.setId(entity.getId());
        dto.setBotellasPorCaja(entity.getBotellasPorCaja());

        ProductoEntity caja = entity.getCajaMaterial();
        if (caja != null) {
            dto.setCajaMaterialId(caja.getId());
            dto.setCajaMaterialNombre(caja.getNombre());
        }

        return dto;
    }
}
