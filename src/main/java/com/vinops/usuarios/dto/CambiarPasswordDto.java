package com.vinops.usuarios.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CambiarPasswordDto(

        @NotBlank
        @Size(min = 6, max = 100)
        String oldPassword,

        @NotBlank
        @Size(min = 6, max = 100)
        String newPassword,

        @NotBlank
        @Size(min = 6, max = 100)
        String repeatNewPassword
) {}
