package com.vinops.usuarios.dto;

import com.vinops.usuarios.entities.RolUsuario;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;

public record UsuarioAdminUpdateDto(

        @Size(max = 150)
        String nombre,

        @Email
        @Size(max = 150)
        String email,

        RolUsuario rol,

        Boolean activo,

        Boolean mustChangePassword
) {}
