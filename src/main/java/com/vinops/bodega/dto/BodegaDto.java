package com.vinops.bodega.dto;

public record BodegaDto(
        Long id,
        String nombre,
        String slug,
        String cif,
        String telefono,
        String email,
        String direccion,
        String localidad,
        String provincia,
        String cp,
        String pais
) {}
