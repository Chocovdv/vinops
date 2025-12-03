package com.vinops.usuarios.controllers;

import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import com.vinops.usuarios.dto.ActualizarPerfilDto;
import com.vinops.usuarios.dto.CambiarPasswordDto;
import com.vinops.usuarios.dto.UsuarioActualDto;
import com.vinops.usuarios.entities.UsuarioEntity;
import com.vinops.usuarios.repositories.UsuarioRepository;
import com.vinops.usuarios.services.UsuarioService;

import jakarta.validation.Valid;

@RestController
@RequestMapping(
        path = "/api/account",
        produces = MediaType.APPLICATION_JSON_VALUE
)
public class AccountController {

    private final UsuarioRepository usuarioRepository;
    private final UsuarioService usuarioService;
    private final PasswordEncoder passwordEncoder;

    public AccountController(
            UsuarioRepository usuarioRepository,
            UsuarioService usuarioService,
            PasswordEncoder passwordEncoder
    ) {
        this.usuarioRepository = usuarioRepository;
        this.usuarioService = usuarioService;
        this.passwordEncoder = passwordEncoder;
    }

    // ==========================
    // PATCH /api/account/password
    // Cambiar MI contraseña
    // ==========================
    @PatchMapping(path = "/password", consumes = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("isAuthenticated()")
    public UsuarioActualDto cambiarPassword(
            Authentication authentication,
            @Valid @RequestBody CambiarPasswordDto body
    ) {
        String username = authentication.getName();

        UsuarioEntity usuario = usuarioRepository
                .findByUsernameIgnoreCaseAndActivoTrue(username)
                .orElseThrow(() -> new java.util.NoSuchElementException(
                        "Usuario no encontrado o inactivo"
                ));

        // 1) Comprobar que las nuevas coinciden
        if (!body.newPassword().equals(body.repeatNewPassword())) {
            throw new IllegalArgumentException("Las contraseñas nuevas no coinciden");
        }

        // 2) Comprobar la contraseña actual
        if (!passwordEncoder.matches(body.oldPassword(), usuario.getPasswordHash())) {
            throw new IllegalArgumentException("La contraseña actual no es correcta");
        }

        // 3) (Opcional) Evitar que la nueva sea igual a la actual
        if (passwordEncoder.matches(body.newPassword(), usuario.getPasswordHash())) {
            throw new IllegalArgumentException("La nueva contraseña no puede ser igual a la actual");
        }

        // 4) Guardar el nuevo hash
        usuario.setPasswordHash(passwordEncoder.encode(body.newPassword()));
        usuario.setMustChangePassword(false);

        usuarioRepository.save(usuario);

        // Devolvemos la info actualizada usando el mismo DTO de /auth/me
        return usuarioService.obtenerUsuarioActualPorUsername(username);
    }

    // ==========================
    // PATCH /api/account/profile
    // Actualizar MI nombre/email
    // ==========================
    @PatchMapping(path = "/profile", consumes = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("isAuthenticated()")
    public UsuarioActualDto actualizarPerfil(
            Authentication authentication,
            @Valid @RequestBody ActualizarPerfilDto body
    ) {
        String username = authentication.getName();

        UsuarioEntity usuario = usuarioRepository
                .findByUsernameIgnoreCaseAndActivoTrue(username)
                .orElseThrow(() -> new java.util.NoSuchElementException(
                        "Usuario no encontrado o inactivo"
                ));

        if (body.nombre() != null) {
            usuario.setNombre(body.nombre());
        }
        if (body.email() != null) {
            usuario.setEmail(body.email());
        }

        usuarioRepository.save(usuario);

        return usuarioService.obtenerUsuarioActualPorUsername(username);
    }
}
