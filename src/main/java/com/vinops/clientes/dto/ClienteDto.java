package com.vinops.clientes.dto;

import com.vinops.clientes.entities.TipoCliente;

/**
 * DTO de lectura para Cliente.
 * Es lo que DEVUELVE la API en los GET/POST/PUT/PATCH.
 */
public record ClienteDto(
        Long id,
        String nombre,
        TipoCliente tipo,
        String cifNif,
        String telefono,
        String email,
        String direccion,
        String cp,
        String localidad,
        String provincia,
        String pais,
        String notas,
        boolean activo
) {}
