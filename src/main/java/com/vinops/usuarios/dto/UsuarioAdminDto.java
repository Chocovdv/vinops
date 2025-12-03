package com.vinops.usuarios.dto;

import com.vinops.usuarios.entities.RolUsuario;

public record UsuarioAdminDto(
        Long id,
        String username,
        String nombre,
        String email,
        RolUsuario rol,
        boolean activo,
        boolean mustChangePassword,
        Long bodegaId,
        String bodegaNombre,
        String bodegaSlug
) {}
