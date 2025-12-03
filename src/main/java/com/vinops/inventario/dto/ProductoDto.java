package com.vinops.inventario.dto;

import com.vinops.inventario.entities.FamiliaMaterial;
import com.vinops.inventario.entities.TipoProducto;

/**
 * DTO de lectura para Producto.
 * Es lo que DEVUELVE la API en los GET/POST/PUT/PATCH.
 */
public record ProductoDto(
        Long id,
        String nombre,
        String descripcion,
        TipoProducto tipoProducto,
        Double precioProfesional,
        Double precioParticular,
        FamiliaMaterial familiaMaterial,
        Integer stockUnidades,
        Integer stockMinimoUnidades,
        boolean activo
) {}
