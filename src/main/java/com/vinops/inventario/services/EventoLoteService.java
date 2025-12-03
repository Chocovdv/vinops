package com.vinops.inventario.services;

import java.time.LocalDateTime;
import java.util.List;
import java.util.NoSuchElementException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.vinops.bodega.entities.BodegaEntity;
import com.vinops.bodega.services.BodegaService;
import com.vinops.inventario.dto.EmbotelladoCreateDto;
import com.vinops.inventario.entities.EventoLoteEntity;
import com.vinops.inventario.entities.LoteEntity;
import com.vinops.inventario.entities.TipoEventoLote;
import com.vinops.inventario.entities.TipoProducto;
import com.vinops.inventario.repositories.EventoLoteRepository;
import com.vinops.inventario.repositories.LoteRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class EventoLoteService {

    private final EventoLoteRepository eventoLoteRepository;
    private final LoteRepository loteRepository;
    private final BodegaService bodegaService;

    // ===== LECTURAS =====

    public List<EventoLoteEntity> listarPorLote(String slugBodega, Long loteId) {
        // Validamos que el lote pertenece a la bodega
        LoteEntity lote = obtenerLoteEnBodega(slugBodega, loteId);
        return eventoLoteRepository.findByLote_Id(lote.getId());
    }

    // ===== ESCRITURAS =====

    @Transactional
    public EventoLoteEntity registrarEmbotellado(String slugBodega, Long loteId, EmbotelladoCreateDto dto) {
        LoteEntity lote = obtenerLoteEnBodega(slugBodega, loteId);

        // Aseguramos que el producto es de tipo VINO
        if (lote.getProducto().getTipoProducto() != TipoProducto.VINO) {
            throw new IllegalArgumentException("Solo se pueden registrar embotellados para productos de tipo VINO");
        }

        // Creamos el evento de lote
        EventoLoteEntity evento = EventoLoteEntity.builder()
                .lote(lote)
                .tipoEvento(TipoEventoLote.EMBOTELLADO)
                .fecha(dto.fecha() != null ? dto.fecha() : LocalDateTime.now())
                .litrosPerdidos(null) // por ahora no usamos litros
                .botellasAfectadas(dto.botellasProducidas())
                .detalle(dto.detalle())
                .build();

        // Sumamos las botellas al stock del lote
        Integer disponiblesActuales = lote.getBotellasDisponibles();
        if (disponiblesActuales == null) {
            disponiblesActuales = 0;
        }
        lote.setBotellasDisponibles(disponiblesActuales + dto.botellasProducidas());

        // Guardamos el evento (el lote se actualiza por dirty-checking)
        return eventoLoteRepository.save(evento);
    }

    // ===== MÉTODO PRIVADO DE APOYO =====

    private LoteEntity obtenerLoteEnBodega(String slugBodega, Long loteId) {
        // Buscamos la bodega por slug
        BodegaEntity bodega = bodegaService.obtenerPorSlug(slugBodega);

        // Buscamos el lote
        LoteEntity lote = loteRepository.findById(loteId)
                .orElseThrow(() -> new NoSuchElementException(
                        "Lote no encontrado: " + loteId
                ));

        // Comprobamos que el lote pertenece a la bodega
        if (!lote.getBodega().getId().equals(bodega.getId())) {
            throw new IllegalArgumentException(
                    "El lote " + loteId + " no pertenece a la bodega " + slugBodega
            );
        }

        return lote;
    }
}
