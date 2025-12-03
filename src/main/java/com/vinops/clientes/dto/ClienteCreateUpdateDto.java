package com.vinops.clientes.dto;

import com.vinops.clientes.entities.TipoCliente;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * DTO de ENTRADA para crear / actualizar (POST y PUT) clientes.
 */
public record ClienteCreateUpdateDto(

        @NotBlank(message = "El nombre del cliente es obligatorio")
        @Size(max = 150, message = "El nombre no puede superar 150 caracteres")
        String nombre,

        @NotNull(message = "El tipo de cliente es obligatorio")
        TipoCliente tipo,

        @Size(max = 20, message = "El CIF/NIF no puede superar los 20 caracteres")
        String cifNif,

        @Size(max = 30, message = "El teléfono no puede superar los 30 caracteres")
        String telefono,

        @Size(max = 150, message = "El email no puede superar los 150 caracteres")
        @Email(message = "El email no tiene un formato válido")
        String email,

        @Size(max = 255, message = "La dirección no puede superar los 255 caracteres")
        String direccion,

        @Size(max = 10, message = "El código postal no puede superar los 10 caracteres")
        String cp,

        @Size(max = 100, message = "La localidad no puede superar los 100 caracteres")
        String localidad,

        @Size(max = 100, message = "La provincia no puede superar los 100 caracteres")
        String provincia,

        @Size(max = 100, message = "El país no puede superar los 100 caracteres")
        String pais,

        String notas
) {}
