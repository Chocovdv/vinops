package com.vinops.usuarios.dto;

import com.vinops.usuarios.entities.RolUsuario;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record UsuarioAdminCreateDto(

        @NotBlank
        @Size(max = 60)
        String username,

        @NotBlank
        @Size(min = 6, max = 100)
        String password,

        @NotBlank
        @Size(max = 150)
        String nombre,

        @Email
        @Size(max = 150)
        String email,

        @NotNull
        RolUsuario rol
) {}
