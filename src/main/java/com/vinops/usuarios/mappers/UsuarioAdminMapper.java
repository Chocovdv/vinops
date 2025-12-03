package com.vinops.usuarios.mappers;

import java.util.List;

import com.vinops.bodega.entities.BodegaEntity;
import com.vinops.usuarios.dto.UsuarioAdminCreateDto;
import com.vinops.usuarios.dto.UsuarioAdminDto;
import com.vinops.usuarios.dto.UsuarioAdminUpdateDto;
import com.vinops.usuarios.entities.UsuarioEntity;

public final class UsuarioAdminMapper {

    private UsuarioAdminMapper() {
    }

    public static UsuarioAdminDto toDto(UsuarioEntity entity) {
        if (entity == null) {
            return null;
        }

        BodegaEntity bodega = entity.getBodega();

        Long bodegaId = bodega != null ? bodega.getId() : null;
        String bodegaNombre = bodega != null ? bodega.getNombre() : null;
        String bodegaSlug = bodega != null ? bodega.getSlug() : null;

        return new UsuarioAdminDto(
                entity.getId(),
                entity.getUsername(),
                entity.getNombre(),
                entity.getEmail(),
                entity.getRol(),
                entity.isActivo(),
                entity.isMustChangePassword(),
                bodegaId,
                bodegaNombre,
                bodegaSlug
        );
    }

    public static List<UsuarioAdminDto> toDtoList(List<UsuarioEntity> entities) {
        return entities.stream()
                .map(UsuarioAdminMapper::toDto)
                .toList();
    }

    /**
     * Crear entidad base a partir del DTO de creación.
     * OJO: aquí NO se asigna el passwordHash, eso se hace fuera
     * con el PasswordEncoder.
     */
    public static UsuarioEntity fromCreate(UsuarioAdminCreateDto dto, BodegaEntity bodega) {
        UsuarioEntity entity = new UsuarioEntity();
        entity.setUsername(dto.username());
        entity.setNombre(dto.nombre());
        entity.setEmail(dto.email());
        entity.setRol(dto.rol());
        entity.setActivo(true);
        // por defecto no obligamos a cambiar password (lo puedes cambiar si quieres)
        entity.setMustChangePassword(false);
        entity.setBodega(bodega);
        return entity;
    }

    /**
     * Actualizar datos editables de un usuario.
     * No tocamos username ni passwordHash.
     */
    public static void applyUpdate(UsuarioEntity entity, UsuarioAdminUpdateDto dto) {
        if (dto.nombre() != null) {
            entity.setNombre(dto.nombre());
        }
        if (dto.email() != null) {
            entity.setEmail(dto.email());
        }
        if (dto.rol() != null) {
            entity.setRol(dto.rol());
        }
        if (dto.activo() != null) {
            entity.setActivo(dto.activo()); // Boolean -> boolean (unboxing)
        }
        if (dto.mustChangePassword() != null) {
            entity.setMustChangePassword(dto.mustChangePassword());
        }
    }
}
