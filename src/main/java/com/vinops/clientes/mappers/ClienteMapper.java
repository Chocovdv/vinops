package com.vinops.clientes.mappers;

import java.util.List;

import com.vinops.clientes.dto.ClienteCreateUpdateDto;
import com.vinops.clientes.dto.ClienteDto;
import com.vinops.clientes.dto.ClientePatchDto;
import com.vinops.clientes.entities.ClienteEntity;

public final class ClienteMapper {

    private ClienteMapper() {}

    // ============================
    // Entity -> DTO (salida)
    // ============================

    public static ClienteDto toDto(ClienteEntity e) {
        return new ClienteDto(
                e.getId(),
                e.getNombre(),
                e.getTipo(),
                e.getCifNif(),
                e.getTelefono(),
                e.getEmail(),
                e.getDireccion(),
                e.getCp(),
                e.getLocalidad(),
                e.getProvincia(),
                e.getPais(),
                e.getNotas(),
                e.isActivo()
        );
    }

    public static List<ClienteDto> toDtoList(List<ClienteEntity> entities) {
        return entities.stream().map(ClienteMapper::toDto).toList();
    }

    // ============================
    // DTO create/update -> Entity NUEVA (para POST)
    // ============================

    public static ClienteEntity fromCreate(ClienteCreateUpdateDto dto) {
        ClienteEntity e = new ClienteEntity();
        e.setNombre(dto.nombre());
        e.setTipo(dto.tipo());
        e.setCifNif(dto.cifNif());
        e.setTelefono(dto.telefono());
        e.setEmail(dto.email());
        e.setDireccion(dto.direccion());
        e.setCp(dto.cp());
        e.setLocalidad(dto.localidad());
        e.setProvincia(dto.provincia());
        e.setPais(dto.pais());
        e.setNotas(dto.notas());
        // Baja lógica: por defecto lo creamos activo
        e.setActivo(true);
        return e;
    }

    // ============================
    // Aplicar UPDATE completo (PUT) sobre una entity existente
    // ============================

    public static void applyUpdate(ClienteEntity target, ClienteCreateUpdateDto dto) {
        target.setNombre(dto.nombre());
        target.setTipo(dto.tipo());
        target.setCifNif(dto.cifNif());
        target.setTelefono(dto.telefono());
        target.setEmail(dto.email());
        target.setDireccion(dto.direccion());
        target.setCp(dto.cp());
        target.setLocalidad(dto.localidad());
        target.setProvincia(dto.provincia());
        target.setPais(dto.pais());
        target.setNotas(dto.notas());
        // aquí NO tocamos activo: se gestiona con /desactivar o con PATCH específico
    }

    // ============================
    // Aplicar PATCH parcial (solo campos no-null)
    // ============================

    public static void applyPatch(ClienteEntity target, ClientePatchDto dto) {

        if (dto.nombre() != null)       target.setNombre(dto.nombre());
        if (dto.tipo() != null)         target.setTipo(dto.tipo());
        if (dto.cifNif() != null)       target.setCifNif(dto.cifNif());
        if (dto.telefono() != null)     target.setTelefono(dto.telefono());
        if (dto.email() != null)        target.setEmail(dto.email());
        if (dto.direccion() != null)    target.setDireccion(dto.direccion());
        if (dto.cp() != null)           target.setCp(dto.cp());
        if (dto.localidad() != null)    target.setLocalidad(dto.localidad());
        if (dto.provincia() != null)    target.setProvincia(dto.provincia());
        if (dto.pais() != null)         target.setPais(dto.pais());
        if (dto.notas() != null)        target.setNotas(dto.notas());
        if (dto.activo() != null)       target.setActivo(dto.activo());
    }
}
