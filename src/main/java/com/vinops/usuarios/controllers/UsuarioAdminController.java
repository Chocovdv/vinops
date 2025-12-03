package com.vinops.usuarios.controllers;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;                    
import org.springframework.security.core.context.SecurityContextHolder;   
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import com.vinops.bodega.entities.BodegaEntity;
import com.vinops.bodega.repositories.BodegaRepository;
import com.vinops.usuarios.dto.UsuarioAdminCreateDto;
import com.vinops.usuarios.dto.UsuarioAdminDto;
import com.vinops.usuarios.dto.UsuarioAdminResetPasswordDto;
import com.vinops.usuarios.dto.UsuarioAdminUpdateDto;
import com.vinops.usuarios.entities.UsuarioEntity;
import com.vinops.usuarios.mappers.UsuarioAdminMapper;
import com.vinops.usuarios.repositories.UsuarioRepository;

import jakarta.validation.Valid;

@RestController
@RequestMapping(
        path = "/api/{slug}/admin/usuarios",
        produces = MediaType.APPLICATION_JSON_VALUE
)
public class UsuarioAdminController {

    private final UsuarioRepository usuarioRepository;
    private final BodegaRepository bodegaRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioAdminController(
            UsuarioRepository usuarioRepository,
            BodegaRepository bodegaRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.usuarioRepository = usuarioRepository;
        this.bodegaRepository = bodegaRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // ==========================
    // GET /api/{slug}/admin/usuarios
    // ==========================
    @GetMapping
    @PreAuthorize("hasRole('ADMIN') and @accesoBodegaService.usuarioActualPuedeAccederABodega(#slug)")
    public List<UsuarioAdminDto> listarPorBodega(@PathVariable("slug") String slug) {
        List<UsuarioEntity> entities = usuarioRepository.findByBodega_SlugIgnoreCase(slug);
        return UsuarioAdminMapper.toDtoList(entities);
    }

    // ==========================
    // GET /api/{slug}/admin/usuarios/{id}
    // ==========================
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') and @accesoBodegaService.usuarioActualPuedeAccederABodega(#slug)")
    public UsuarioAdminDto obtenerPorId(
            @PathVariable("slug") String slug,
            @PathVariable("id") Long id
    ) {
        UsuarioEntity entity = usuarioRepository
                .findByIdAndBodega_SlugIgnoreCase(id, slug)
                .orElseThrow(() -> new java.util.NoSuchElementException(
                        "Usuario no encontrado para esta bodega: " + id
                ));
        return UsuarioAdminMapper.toDto(entity);
    }

    // ==========================
    // POST /api/{slug}/admin/usuarios
    // ==========================
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN') and @accesoBodegaService.usuarioActualPuedeAccederABodega(#slug)")
    public UsuarioAdminDto crear(
            @PathVariable("slug") String slug,
            @Valid @RequestBody UsuarioAdminCreateDto body
    ) {
        if (usuarioRepository.existsByUsernameIgnoreCase(body.username())) {
            throw new IllegalArgumentException("Ya existe un usuario con ese username");
        }

        BodegaEntity bodega = bodegaRepository.findBySlugIgnoreCase(slug)
                .orElseThrow(() -> new java.util.NoSuchElementException(
                        "Bodega no encontrada para slug: " + slug
                ));

        UsuarioEntity entity = UsuarioAdminMapper.fromCreate(body, bodega);

        String hash = passwordEncoder.encode(body.password());
        entity.setPasswordHash(hash);

        UsuarioEntity guardado = usuarioRepository.save(entity);

        UsuarioEntity recargado = usuarioRepository
                .findByIdAndBodega_SlugIgnoreCase(guardado.getId(), slug)
                .orElseThrow(() -> new java.util.NoSuchElementException(
                        "Usuario no encontrado tras guardar: " + guardado.getId()
                ));

        return UsuarioAdminMapper.toDto(recargado);
    }

    // ==========================
    // PUT /api/{slug}/admin/usuarios/{id}
    // ==========================
    @PutMapping(path = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('ADMIN') and @accesoBodegaService.usuarioActualPuedeAccederABodega(#slug)")
    public UsuarioAdminDto actualizar(
            @PathVariable("slug") String slug,
            @PathVariable("id") Long id,
            @Valid @RequestBody UsuarioAdminUpdateDto body
    ) {
        UsuarioEntity entity = usuarioRepository
                .findByIdAndBodega_SlugIgnoreCase(id, slug)
                .orElseThrow(() -> new java.util.NoSuchElementException(
                        "Usuario no encontrado para esta bodega: " + id
                ));

        UsuarioAdminMapper.applyUpdate(entity, body);
        UsuarioEntity guardado = usuarioRepository.save(entity);

        UsuarioEntity recargado = usuarioRepository
                .findByIdAndBodega_SlugIgnoreCase(guardado.getId(), slug)
                .orElseThrow(() -> new java.util.NoSuchElementException(
                        "Usuario no encontrado tras guardar: " + guardado.getId()
                ));

        return UsuarioAdminMapper.toDto(recargado);
    }

    // ==========================
    // PATCH /api/{slug}/admin/usuarios/{id}/reset-password
    // ==========================
    @PatchMapping(path = "/{id}/reset-password", consumes = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('ADMIN') and @accesoBodegaService.usuarioActualPuedeAccederABodega(#slug)")
    public UsuarioAdminDto resetPassword(
            @PathVariable("slug") String slug,
            @PathVariable("id") Long id,
            @Valid @RequestBody UsuarioAdminResetPasswordDto body
    ) {
        UsuarioEntity entity = usuarioRepository
                .findByIdAndBodega_SlugIgnoreCase(id, slug)
                .orElseThrow(() -> new java.util.NoSuchElementException(
                        "Usuario no encontrado para esta bodega: " + id
                ));

        entity.setPasswordHash(passwordEncoder.encode(body.newPassword()));

        if (body.mustChangePassword() != null) {
            entity.setMustChangePassword(body.mustChangePassword());
        }

        UsuarioEntity guardado = usuarioRepository.save(entity);

        UsuarioEntity recargado = usuarioRepository
                .findByIdAndBodega_SlugIgnoreCase(guardado.getId(), slug)
                .orElseThrow(() -> new java.util.NoSuchElementException(
                        "Usuario no encontrado tras guardar: " + guardado.getId()
                ));

        return UsuarioAdminMapper.toDto(recargado);
    }

    // ==========================
    // DELETE /api/{slug}/admin/usuarios/{id}
    // ==========================
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN') and @accesoBodegaService.usuarioActualPuedeAccederABodega(#slug)")
    public void eliminar(
            @PathVariable("slug") String slug,
            @PathVariable("id") Long id
    ) {
        UsuarioEntity entity = usuarioRepository
                .findByIdAndBodega_SlugIgnoreCase(id, slug)
                .orElseThrow(() -> new java.util.NoSuchElementException(
                        "Usuario no encontrado para esta bodega: " + id
                ));

        // comprobar usuario autenticado
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String currentUsername = (auth != null ? auth.getName() : null);

        if (currentUsername != null &&
        	    currentUsername.equalsIgnoreCase(entity.getUsername())) {

        	    // Evitamos que un admin se borre a sí mismo
        	    throw new IllegalArgumentException(
        	            "No puedes eliminar tu propio usuario. Pide a otro administrador que lo haga."
        	    );
        	}


        usuarioRepository.delete(entity);
    }
}
