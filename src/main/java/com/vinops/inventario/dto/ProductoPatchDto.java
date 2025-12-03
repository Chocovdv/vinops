package com.vinops.inventario.dto;

import com.vinops.inventario.entities.FamiliaMaterial;

import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record ProductoPatchDto(

        @Size(max = 150, message = "El nombre no puede superar los 150 caracteres")
        String nombre,

        String descripcion,

        @PositiveOrZero(message = "El precio profesional no puede ser negativo")
        Double precioProfesional,

        @PositiveOrZero(message = "El precio particular no puede ser negativo")
        Double precioParticular,

        FamiliaMaterial familiaMaterial,

        @PositiveOrZero(message = "El stock no puede ser negativo")
        Integer stockUnidades,

        @PositiveOrZero(message = "El stock mínimo no puede ser negativo")
        Integer stockMinimoUnidades,

        Boolean activo
) {}
