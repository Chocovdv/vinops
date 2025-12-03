package com.vinops.chat.service;

import java.security.SecureRandom;
import java.text.Normalizer;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.vinops.bodega.entities.BodegaEntity;
import com.vinops.bodega.repositories.BodegaRepository;
import com.vinops.chat.dto.BodegaRegistroResultDto;
import com.vinops.chat.dto.ResumenBodegaDto;
import com.vinops.usuarios.entities.RolUsuario;
import com.vinops.usuarios.entities.UsuarioEntity;
import com.vinops.usuarios.repositories.UsuarioRepository;

/**
 * Servicio que, a partir del ResumenBodegaDto que devuelve el asistente,
 * crea realmente la bodega y un usuario administrador asociado.
 */
@Service
@Transactional
public class RegistroBodegaService {

    private final BodegaRepository bodegaRepository;
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final SecureRandom random = new SecureRandom();

    public RegistroBodegaService(
            BodegaRepository bodegaRepository,
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.bodegaRepository = bodegaRepository;
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * Crea una nueva bodega + usuario admin a partir de los datos del asistente.
     * Devuelve id + slug + credenciales del admin.
     */
    public BodegaRegistroResultDto registrarNuevaBodega(ResumenBodegaDto datos) {

        if (datos == null ||
            datos.getNombreBodega() == null ||
            datos.getNombreBodega().isBlank()) {

            throw new IllegalArgumentException(
                "El nombre de la bodega es obligatorio para crearla desde el asistente");
        }

        // 1) Generar slug único a partir del nombre
        String baseSlug = slugify(datos.getNombreBodega());
        String slug = ensureUniqueSlug(baseSlug);

        // 2) Crear la entidad BodegaEntity
        BodegaEntity bodega = new BodegaEntity();
        bodega.setNombre(datos.getNombreBodega().trim());
        bodega.setSlug(slug);

        bodega.setCif(valueOrEmpty(datos.getCif()));
        bodega.setTelefono(valueOrEmpty(datos.getTelefono()));
        bodega.setEmail(valueOrEmpty(datos.getEmail()));
        bodega.setDireccion(valueOrEmpty(datos.getDireccion()));
        bodega.setLocalidad(valueOrEmpty(datos.getLocalidad()));
        bodega.setProvincia(valueOrEmpty(datos.getProvincia()));
        bodega.setCp(valueOrEmpty(datos.getCp()));
        bodega.setPais(valueOrEmpty(datos.getPais()));

        bodega = bodegaRepository.save(bodega);

        // 3) Crear usuario administrador para esta bodega
        String adminUsername = generarUsernameAdmin(slug);
        String adminPassword = generarPassword(10);

        UsuarioEntity admin = new UsuarioEntity();
        admin.setBodega(bodega);
        admin.setUsername(adminUsername);
        admin.setNombre("Administrador " + bodega.getNombre());

        String emailAdmin = !valueOrEmpty(datos.getEmail()).isBlank()
                ? datos.getEmail().trim()
                : "admin@" + slug + ".demo";

        admin.setEmail(emailAdmin);
        admin.setRol(RolUsuario.ADMIN);
        admin.setPasswordHash(passwordEncoder.encode(adminPassword));
        admin.setMustChangePassword(true);
        admin.setActivo(true);

        usuarioRepository.save(admin);

        return new BodegaRegistroResultDto(
                bodega.getId(),
                slug,
                adminUsername,
                adminPassword
        );
    }

    // =====================
    // Helpers privados
    // =====================

    private String valueOrEmpty(String value) {
        return value != null ? value.trim() : "";
    }

    private String slugify(String nombre) {
        String n = nombre != null ? nombre : "";
        String normalizado = Normalizer.normalize(n, Normalizer.Form.NFD);
        String sinAcentos = normalizado.replaceAll("\\p{InCombiningDiacriticalMarks}+", "");
        String slug = sinAcentos
                .toLowerCase()
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("^-+", "")
                .replaceAll("-+$", "");

        if (slug.isBlank()) {
            slug = "bodega";
        }
        if (slug.length() > 60) {
            slug = slug.substring(0, 60);
        }
        return slug;
    }

    private String ensureUniqueSlug(String baseSlug) {
        String slug = baseSlug;
        int counter = 2;

        while (bodegaRepository.findBySlugIgnoreCase(slug).isPresent()) {
            String suffix = "-" + counter;
            int maxLen = 60 - suffix.length();
            String candidate = baseSlug;
            if (candidate.length() > maxLen) {
                candidate = candidate.substring(0, maxLen);
            }
            slug = candidate + suffix;
            counter++;
        }
        return slug;
    }

    private String generarUsernameAdmin(String slug) {
        String base = "admin_" + (slug != null ? slug : "bodega");
        // quitar caracteres raros
        base = base.replaceAll("[^a-z0-9_]", "");
        if (base.length() > 60) {
            base = base.substring(0, 60);
        }
        String username = base;
        int counter = 2;
        while (usuarioRepository.existsByUsernameIgnoreCase(username)) {
            String suffix = "_" + counter;
            int maxLen = 60 - suffix.length();
            String candidate = base;
            if (candidate.length() > maxLen) {
                candidate = candidate.substring(0, maxLen);
            }
            username = candidate + suffix;
            counter++;
        }
        return username;
    }

    private String generarPassword(int length) {
        String chars = "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnpqrstuvwxyz23456789";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < length; i++) {
            int idx = random.nextInt(chars.length());
            sb.append(chars.charAt(idx));
        }
        return sb.toString();
    }
}
