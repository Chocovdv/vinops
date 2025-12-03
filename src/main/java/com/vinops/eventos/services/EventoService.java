package com.vinops.eventos.services;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.NoSuchElementException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.vinops.bodega.entities.BodegaEntity;
import com.vinops.bodega.repositories.BodegaRepository;
import com.vinops.eventos.entities.EventoEntity;
import com.vinops.eventos.entities.TipoEvento;
import com.vinops.eventos.repositories.EventoRepository;

@Service
@Transactional(readOnly = true)
public class EventoService {

    private final EventoRepository eventoRepository;
    private final BodegaRepository bodegaRepository;

    public EventoService(EventoRepository eventoRepository, BodegaRepository bodegaRepository) {
        this.eventoRepository = eventoRepository;
        this.bodegaRepository = bodegaRepository;
    }

    private BodegaEntity obtenerBodegaPorSlug(String slug) {
        return bodegaRepository.findBySlugIgnoreCase(slug)
                .orElseThrow(() -> new NoSuchElementException(
                        "Bodega no encontrada para slug: " + slug
                ));
    }

    // ==========================
    // LISTADOS
    // ==========================

    public List<EventoEntity> listarPorSlugBodega(String slug) {
        BodegaEntity bodega = obtenerBodegaPorSlug(slug);
        return eventoRepository.findByBodega_Id(bodega.getId());
    }

    public List<EventoEntity> listarFiltrado(
            String slug,
            TipoEvento tipo,
            LocalDate desde,
            LocalDate hasta,
            String q
    ) {
        BodegaEntity bodega = obtenerBodegaPorSlug(slug);

        LocalDateTime desdeDateTime = (desde != null) ? desde.atStartOfDay() : null;
        LocalDateTime hastaDateTime = (hasta != null) ? hasta.atTime(LocalTime.MAX) : null;

        String qNormalizado = (q != null && !q.isBlank()) ? q : null;

        return eventoRepository.buscarFiltrado(
                bodega.getId(),
                tipo,
                desdeDateTime,
                hastaDateTime,
                qNormalizado
        );
    }

    public EventoEntity obtenerPorIdYSlug(String slug, Long eventoId) {
        BodegaEntity bodega = obtenerBodegaPorSlug(slug);

        return eventoRepository.findByIdAndBodega_Id(eventoId, bodega.getId())
                .orElseThrow(() -> new NoSuchElementException(
                        "Evento no encontrado para esta bodega: " + eventoId
                ));
    }

    // ==========================
    // CREAR / GUARDAR / ELIMINAR
    // ==========================

    @Transactional
    public EventoEntity crearParaBodega(String slug, EventoEntity datos) {
        BodegaEntity bodega = obtenerBodegaPorSlug(slug);
        datos.setId(null);
        datos.setBodega(bodega);
        validarEvento(datos);
        return eventoRepository.save(datos);
    }

    @Transactional
    public EventoEntity guardarValidando(EventoEntity evento) {
        if (evento.getBodega() == null || evento.getBodega().getId() == null) {
            throw new IllegalArgumentException("El evento debe tener una bodega asociada");
        }
        validarEvento(evento);
        return eventoRepository.save(evento);
    }

    @Transactional
    public void eliminarParaBodega(String slug, Long eventoId) {
        EventoEntity evento = obtenerPorIdYSlug(slug, eventoId);
        eventoRepository.delete(evento);
    }

    // ==========================
    // VALIDACIONES DE NEGOCIO
    // ==========================

    private void validarEvento(EventoEntity e) {
        if (e.getTipo() == null) {
            throw new IllegalArgumentException("El tipo de evento es obligatorio");
        }
        if (e.getNombre() == null || e.getNombre().isBlank()) {
            throw new IllegalArgumentException("El nombre del evento es obligatorio");
        }
        if (e.getFecha() == null) {
            throw new IllegalArgumentException("La fecha del evento es obligatoria");
        }
    }
}
