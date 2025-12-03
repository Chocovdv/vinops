package com.vinops.bodega.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;

public record BodegaPatchDto(

        @Size(max = 150, message = "El nombre no debe superar los 150 caracteres")
        String nombre,

        @Size(max = 60, message = "El slug no puede superar los 60 caracteres")
        String slug,

        @Size(max = 20, message = "El CIF no puede superar los 20 caracteres")
        String cif,

        @Size(max = 30, message = "El teléfono no puede superar los 30 caracteres")
        String telefono,

        @Size(max = 150, message = "El email no puede superar los 150 caracteres")
        @Email(message = "El email no tiene un formato válido")
        String email,

        @Size(max = 255, message = "La dirección no puede superar los 255 caracteres")
        String direccion,

        @Size(max = 100, message = "La localidad no puede superar los 100 caracteres")
        String localidad,

        @Size(max = 100, message = "La provincia no puede superar los 100 caracteres")
        String provincia,

        @Size(max = 10, message = "El código postal no puede superar los 10 caracteres")
        String cp,

        @Size(max = 100, message = "El país no puede superar los 100 caracteres")
        String pais
) { }
