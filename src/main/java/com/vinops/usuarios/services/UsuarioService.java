package com.vinops.usuarios.services;

import java.util.NoSuchElementException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.vinops.usuarios.dto.UsuarioActualDto;
import com.vinops.usuarios.entities.UsuarioEntity;
import com.vinops.usuarios.repositories.UsuarioRepository;

@Service
@Transactional(readOnly = true)
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;

    public UsuarioService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    public UsuarioActualDto obtenerUsuarioActualPorUsername(String username) {
        UsuarioEntity usuario = usuarioRepository
                .findByUsernameIgnoreCaseAndActivoTrue(username)
                .orElseThrow(() -> new NoSuchElementException("Usuario no encontrado o inactivo"));

        return UsuarioActualDto.builder()
                .id(usuario.getId())
                .username(usuario.getUsername())
                .email(usuario.getEmail())
                .nombre(usuario.getNombre())
                .rol(usuario.getRol())
                .mustChangePassword(usuario.isMustChangePassword())
                .activo(usuario.isActivo())
                .bodegaId(usuario.getBodega().getId())
                .bodegaSlug(usuario.getBodega().getSlug())
                .bodegaNombre(usuario.getBodega().getNombre())
                .build();
    }
}
