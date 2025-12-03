package com.vinops.usuarios.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;

public record ActualizarPerfilDto(

        @Size(max = 150)
        String nombre,

        @Email
        @Size(max = 150)
        String email
) {}
