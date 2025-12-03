package com.vinops.eventos.controllers;

import java.time.LocalDate;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.vinops.eventos.dto.EventoCreateUpdateDto;
import com.vinops.eventos.dto.EventoDto;
import com.vinops.eventos.dto.EventoPatchDto;
import com.vinops.eventos.entities.EventoEntity;
import com.vinops.eventos.entities.TipoEvento;
import com.vinops.eventos.mappers.EventoMapper;
import com.vinops.eventos.services.EventoService;

import jakarta.validation.Valid;

@RestController
@RequestMapping(
        path = "/api/{slug}/eventos",
        produces = MediaType.APPLICATION_JSON_VALUE
)
public class EventoController {

    private final EventoService eventoService;

    public EventoController(EventoService eventoService) {
        this.eventoService = eventoService;
    }

    // ==========================
    // GET /api/{slug}/eventos
    // con filtros opcionales
    // ==========================
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','OPERARIO') and @accesoBodegaService.usuarioActualPuedeAccederABodega(#slug)")
    public List<EventoDto> listar(
            @PathVariable("slug") String slug,
            @RequestParam(name = "tipo", required = false) TipoEvento tipo,
            @RequestParam(name = "desde", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(name = "hasta", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
            @RequestParam(name = "q", required = false) String q
    ) {
        List<EventoEntity> entities = eventoService.listarFiltrado(slug, tipo, desde, hasta, q);
        return EventoMapper.toDtoList(entities);
    }

    // ==========================
    // GET /api/{slug}/eventos/{id}
    // ==========================
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','OPERARIO') and @accesoBodegaService.usuarioActualPuedeAccederABodega(#slug)")
    public EventoDto obtenerPorId(
            @PathVariable("slug") String slug,
            @PathVariable("id") Long id
    ) {
        EventoEntity entity = eventoService.obtenerPorIdYSlug(slug, id);
        return EventoMapper.toDto(entity);
    }

    // ==========================
    // POST /api/{slug}/eventos
    // ==========================
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('ADMIN','OPERARIO') and @accesoBodegaService.usuarioActualPuedeAccederABodega(#slug)")
    public EventoDto crear(
            @PathVariable("slug") String slug,
            @Valid @RequestBody EventoCreateUpdateDto body
    ) {
        EventoEntity nuevo = EventoMapper.fromCreate(body);
        EventoEntity guardado = eventoService.crearParaBodega(slug, nuevo);
        return EventoMapper.toDto(guardado);
    }

    // ==========================
    // PUT /api/{slug}/eventos/{id}
    // ==========================
    @PutMapping(path = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasAnyRole('ADMIN','OPERARIO') and @accesoBodegaService.usuarioActualPuedeAccederABodega(#slug)")
    public EventoDto actualizar(
            @PathVariable("slug") String slug,
            @PathVariable("id") Long id,
            @Valid @RequestBody EventoCreateUpdateDto body
    ) {
        EventoEntity existente = eventoService.obtenerPorIdYSlug(slug, id);
        EventoMapper.applyUpdate(existente, body);
        EventoEntity guardado = eventoService.guardarValidando(existente);
        return EventoMapper.toDto(guardado);
    }

    // ==========================
    // PATCH /api/{slug}/eventos/{id}
    // ==========================
    @PatchMapping(path = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasAnyRole('ADMIN','OPERARIO') and @accesoBodegaService.usuarioActualPuedeAccederABodega(#slug)")
    public EventoDto patch(
            @PathVariable("slug") String slug,
            @PathVariable("id") Long id,
            @Valid @RequestBody EventoPatchDto body
    ) {
        EventoEntity existente = eventoService.obtenerPorIdYSlug(slug, id);
        EventoMapper.applyPatch(existente, body);
        EventoEntity guardado = eventoService.guardarValidando(existente);
        return EventoMapper.toDto(guardado);
    }

    // ==========================
    // DELETE /api/{slug}/eventos/{id}
    // (si quieres, solo ADMIN)
    // ==========================
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN') and @accesoBodegaService.usuarioActualPuedeAccederABodega(#slug)")
    public void eliminar(
            @PathVariable("slug") String slug,
            @PathVariable("id") Long id
    ) {
        eventoService.eliminarParaBodega(slug, id);
    }
}
