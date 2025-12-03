package com.vinops.usuarios.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UsuarioAdminResetPasswordDto(

        @NotBlank
        @Size(min = 6, max = 100)
        String newPassword,

        Boolean mustChangePassword
) {}
