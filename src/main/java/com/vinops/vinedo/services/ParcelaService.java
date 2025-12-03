package com.vinops.vinedo.services;

import java.util.List;
import java.util.NoSuchElementException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.vinops.bodega.entities.BodegaEntity;
import com.vinops.bodega.services.BodegaService;
import com.vinops.vinedo.entities.ParcelaEntity;
import com.vinops.vinedo.repositories.ParcelaRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ParcelaService {

    private final ParcelaRepository parcelaRepository;
    private final BodegaService bodegaService;

    // ========= LECTURAS =========

    public List<ParcelaEntity> listarPorSlugBodega(String slugBodega) {
        BodegaEntity bodega = bodegaService.obtenerPorSlug(slugBodega);
        return parcelaRepository.findByBodega_Id(bodega.getId());
    }

    public ParcelaEntity obtenerPorIdYSlug(String slugBodega, Long parcelaId) {
        BodegaEntity bodega = bodegaService.obtenerPorSlug(slugBodega);

        return parcelaRepository.findByIdAndBodega_Id(parcelaId, bodega.getId())
                .orElseThrow(() -> new NoSuchElementException(
                        "Parcela no encontrada para id " + parcelaId +
                        " en la bodega con slug " + slugBodega
                ));
    }

    // ========= ESCRITURAS =========

    @Transactional
    public ParcelaEntity crearParaBodega(String slugBodega, ParcelaEntity datos) {
        BodegaEntity bodega = bodegaService.obtenerPorSlug(slugBodega);

        datos.setId(null);
        datos.setBodega(bodega);

        return guardarValidando(datos);
    }

    /**
     * Guarda una parcela (nueva o existente) aplicando reglas:
     * - Debe tener bodega asignada.
     * - nombre único por bodega (ignorando mayúsculas/minúsculas).
     */
    @Transactional
    public ParcelaEntity guardarValidando(ParcelaEntity parcela) {

        if (parcela.getBodega() == null || parcela.getBodega().getId() == null) {
            throw new IllegalArgumentException("La parcela debe tener una bodega asignada");
        }

        if (parcela.getNombre() == null || parcela.getNombre().isBlank()) {
            throw new IllegalArgumentException("El nombre de la parcela es obligatorio");
        }

        // Comprobamos unicidad de nombre dentro de la misma bodega,
        // permitiendo que coincida consigo misma (mismo id).
        parcelaRepository.findByBodega_IdAndNombreIgnoreCase(
                        parcela.getBodega().getId(),
                        parcela.getNombre()
                )
                .ifPresent(other -> {
                    if (parcela.getId() == null || !other.getId().equals(parcela.getId())) {
                        throw new IllegalArgumentException(
                                "Ya existe una parcela con el nombre '" + parcela.getNombre() +
                                "' en esta bodega"
                        );
                    }
                });

        return parcelaRepository.save(parcela);
    }

    @Transactional
    public void eliminarParaBodega(String slugBodega, Long parcelaId) {
        ParcelaEntity existente = obtenerPorIdYSlug(slugBodega, parcelaId);
        parcelaRepository.delete(existente);
        // En la BD, registros_vinedo tiene FK ON DELETE CASCADE,
        // así que se borran los registros asociados automáticamente.
    }
}
