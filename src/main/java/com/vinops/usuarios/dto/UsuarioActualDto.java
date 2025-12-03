package com.vinops.usuarios.dto;

import com.vinops.usuarios.entities.RolUsuario;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UsuarioActualDto {

    private Long id;

    private String username;
    private String email;
    private String nombre;

    private RolUsuario rol;

    private boolean mustChangePassword;
    private boolean activo;

    // Info básica de la bodega a la que pertenece el usuario
    private Long bodegaId;
    private String bodegaSlug;
    private String bodegaNombre;
}
