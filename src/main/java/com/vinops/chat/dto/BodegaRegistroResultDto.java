package com.vinops.chat.dto;

/**
 * Resultado de crear una nueva bodega desde el asistente:
 * incluye identificador, slug y credenciales del usuario administrador.
 */
public record BodegaRegistroResultDto(
        Long bodegaId,
        String slug,
        String adminUsername,
        String adminPassword
) {}
