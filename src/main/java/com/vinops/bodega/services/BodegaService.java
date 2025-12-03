package com.vinops.bodega.services;

import java.util.List;
import java.util.NoSuchElementException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.vinops.bodega.entities.BodegaEntity;
import com.vinops.bodega.repositories.BodegaRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BodegaService {

    private final BodegaRepository bodegaRepository;

    // ========== LECTURAS ==========

    public List<BodegaEntity> listar() {
        return bodegaRepository.findAll();
    }

    public BodegaEntity obtenerPorId(Long id) {
        return bodegaRepository.findById(id)
                .orElseThrow(() ->
                        new NoSuchElementException("Bodega no encontrada para id: " + id));
    }

    public BodegaEntity obtenerPorSlug(String slug) {
        return bodegaRepository.findBySlugIgnoreCase(slug)
                .orElseThrow(() -> new NoSuchElementException(
                        "Bodega no encontrada para slug: " + slug));
    }

    // ========== ESCRITURAS ==========

    @Transactional
    public BodegaEntity crear(BodegaEntity nueva) {
        // por si acaso viene con id, nos aseguramos de que se crea una nueva fila
        nueva.setId(null);

        validarSlugUnico(nueva);

        return bodegaRepository.save(nueva);
    }

    /**
     * Guarda una bodega existente (o nueva si id == null).
     * Lo usamos desde PUT y PATCH, después de aplicar el mapper.
     */
    @Transactional
    public BodegaEntity guardar(BodegaEntity existente) {

        validarSlugUnico(existente);

        return bodegaRepository.save(existente);
    }

    /**
     * Método de actualización
     */
    @Transactional
    public BodegaEntity actualizar(Long id, BodegaEntity datos) {
        BodegaEntity existente = obtenerPorId(id);

        existente.setNombre(datos.getNombre());
        existente.setSlug(datos.getSlug());
        existente.setCif(datos.getCif());
        existente.setTelefono(datos.getTelefono());
        existente.setEmail(datos.getEmail());
        existente.setDireccion(datos.getDireccion());
        existente.setLocalidad(datos.getLocalidad());
        existente.setProvincia(datos.getProvincia());
        existente.setCp(datos.getCp());
        existente.setPais(datos.getPais());

        validarSlugUnico(existente);

        return bodegaRepository.save(existente);
    }

    @Transactional
    public void eliminar(Long id) {
        BodegaEntity existente = obtenerPorId(id);
        bodegaRepository.delete(existente);
    }

    // ========== VALIDACIÓN DE SLUG ÚNICO ==========

    private void validarSlugUnico(BodegaEntity bodega) {
        String slug = bodega.getSlug();

        if (slug == null || slug.isBlank()) {
            throw new IllegalArgumentException("El slug de la bodega es obligatorio");
        }

        bodegaRepository.findBySlugIgnoreCase(slug)
                .ifPresent(other -> {
                    // Si estamos creando (id null) o es otra bodega distinta → error
                    if (bodega.getId() == null || !other.getId().equals(bodega.getId())) {
                        throw new IllegalArgumentException(
                                "Ya existe otra bodega con el slug '" + slug + "'"
                        );
                    }
                });
    }
}
