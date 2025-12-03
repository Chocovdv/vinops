package com.vinops.inventario.controllers;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.vinops.inventario.dto.EmbotelladoCreateDto;
import com.vinops.inventario.dto.EventoLoteDto;
import com.vinops.inventario.entities.EventoLoteEntity;
import com.vinops.inventario.mappers.EventoLoteMapper;
import com.vinops.inventario.services.EventoLoteService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping(
        path = "/api/{slug}/inventario/lotes/{loteId}/embotellados",
        produces = MediaType.APPLICATION_JSON_VALUE
)
@RequiredArgsConstructor
public class EventoLoteController {

    private final EventoLoteService eventoLoteService;

    // ==========================
    // GET /api/{slug}/inventario/lotes/{loteId}/embotellados
    // ==========================
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','OPERARIO') and @accesoBodegaService.usuarioActualPuedeAccederABodega(#slug)")
    public List<EventoLoteDto> listarPorLote(
            @PathVariable("slug") String slug,
            @PathVariable("loteId") Long loteId
    ) {
        List<EventoLoteEntity> eventos = eventoLoteService.listarPorLote(slug, loteId);
        return EventoLoteMapper.toDtoList(eventos);
    }

    // ==========================
    // POST /api/{slug}/inventario/lotes/{loteId}/embotellados
    // Registra un embotellado y suma stock al lote
    // ==========================
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('ADMIN','OPERARIO') and @accesoBodegaService.usuarioActualPuedeAccederABodega(#slug)")
    public EventoLoteDto registrarEmbotellado(
            @PathVariable("slug") String slug,
            @PathVariable("loteId") Long loteId,
            @Valid @RequestBody EmbotelladoCreateDto body
    ) {
        EventoLoteEntity evento = eventoLoteService.registrarEmbotellado(slug, loteId, body);
        return EventoLoteMapper.toDto(evento);
    }
}
