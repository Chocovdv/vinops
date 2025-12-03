package com.vinops.inventario.dto;

import com.vinops.inventario.entities.FamiliaMaterial;
import com.vinops.inventario.entities.TipoProducto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

/**
 * DTO de ENTRADA para crear / actualizar (POST y PUT) productos.
 * No lleva id ni bodega, eso lo gestiona el backend.
 *
 * Reglas:
 * - Si tipoProducto = VINO:
 *      precioProfesional y precioParticular deben venir informados (validaremos en el service).
 * - Si tipoProducto = MATERIAL:
 *      familiaMaterial, stockUnidades y stockMinimoUnidades deben venir informados (también en service).
 */
public record ProductoCreateUpdateDto(

        @NotBlank(message = "El nombre del producto es obligatorio")
        @Size(max = 150, message = "El nombre no puede superar los 150 caracteres")
        String nombre,

        String descripcion,

        @NotNull(message = "El tipo de producto es obligatorio (VINO o MATERIAL)")
        TipoProducto tipoProducto,

        // SOLO VINO (permitimos null aquí, pero lo validamos en el service)
        @PositiveOrZero(message = "El precio profesional no puede ser negativo")
        Double precioProfesional,

        @PositiveOrZero(message = "El precio particular no puede ser negativo")
        Double precioParticular,

        // SOLO MATERIAL
        FamiliaMaterial familiaMaterial,

        @PositiveOrZero(message = "El stock no puede ser negativo")
        Integer stockUnidades,

        @PositiveOrZero(message = "El stock mínimo no puede ser negativo")
        Integer stockMinimoUnidades
) {}
