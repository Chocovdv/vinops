package com.vinops.security.access;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;   

import com.vinops.usuarios.entities.UsuarioEntity;
import com.vinops.usuarios.repositories.UsuarioRepository;

/**
 * Servicio de ayuda para comprobar si el usuario autenticado
 * puede acceder a una bodega (por slug).
 *
 * Lo usaremos desde @PreAuthorize en los controladores.
 */
@Component("accesoBodegaService")
public class AccesoBodegaService {

    private final UsuarioRepository usuarioRepository;

    public AccesoBodegaService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    @Transactional(readOnly = true)
    public boolean usuarioActualPuedeAccederABodega(String slugBodega) {
        if (slugBodega == null) {
            return false;
        }

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            return false;
        }

        String username = auth.getName();

        UsuarioEntity usuario = usuarioRepository
                .findByUsernameIgnoreCaseAndActivoTrue(username)
                .orElse(null);

        if (usuario == null || usuario.getBodega() == null) {
            return false;
        }

        String slugUsuario = usuario.getBodega().getSlug();
        if (slugUsuario == null) {
            return false;
        }

        return slugUsuario.equalsIgnoreCase(slugBodega);
    }
}
