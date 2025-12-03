package com.vinops.bodega.controllers;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.vinops.bodega.dto.BodegaCreateUpdateDto;
import com.vinops.bodega.dto.BodegaDto;
import com.vinops.bodega.dto.BodegaPatchDto;
import com.vinops.bodega.entities.BodegaEntity;
import com.vinops.bodega.mappers.BodegaMapper;
import com.vinops.bodega.services.BodegaService;

import jakarta.validation.Valid;

@RestController
@RequestMapping(path = "/api/bodegas", produces = MediaType.APPLICATION_JSON_VALUE)
public class BodegaController {

    private final BodegaService bodegaService;

    public BodegaController(BodegaService bodegaService) {
        this.bodegaService = bodegaService;
    }

    // ==========================
    // GET /api/bodegas
    // ==========================
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','OPERARIO')")
    public List<BodegaDto> getAll() {
        return BodegaMapper.toDtoList(bodegaService.listar());
    }

    // ==========================
    // GET /api/bodegas/{id}
    // ==========================
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','OPERARIO')")
    public BodegaDto getById(@PathVariable Long id) {
        BodegaEntity entity = bodegaService.obtenerPorId(id);
        return BodegaMapper.toDto(entity);
    }

    // ==========================
    // GET /api/bodegas/slug/{slug}
    // ==========================
    @GetMapping("/slug/{slug}")
    @PreAuthorize("hasAnyRole('ADMIN','OPERARIO')")
    public BodegaDto getBySlug(@PathVariable String slug) {
        BodegaEntity entity = bodegaService.obtenerPorSlug(slug);
        return BodegaMapper.toDto(entity);
    }

    // ==========================
    // POST /api/bodegas
    // ==========================
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public BodegaDto crear(@Valid @RequestBody BodegaCreateUpdateDto body) {
        BodegaEntity nueva = BodegaMapper.fromCreate(body);
        BodegaEntity guardada = bodegaService.crear(nueva);
        return BodegaMapper.toDto(guardada);
    }

    // ==========================
    // PUT /api/bodegas/{id}
    // ==========================
    @PutMapping(path = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('ADMIN')")
    public BodegaDto actualizar(
            @PathVariable Long id,
            @Valid @RequestBody BodegaCreateUpdateDto body
    ) {
        BodegaEntity existente = bodegaService.obtenerPorId(id);
        BodegaMapper.applyUpdate(existente, body);
        BodegaEntity guardada = bodegaService.guardar(existente);
        return BodegaMapper.toDto(guardada);
    }

    // ==========================
    // PATCH /api/bodegas/{id}
    // ==========================
    @PatchMapping(path = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('ADMIN')")
    public BodegaDto patch(
            @PathVariable Long id,
            @Valid @RequestBody BodegaPatchDto body
    ) {
        BodegaEntity existente = bodegaService.obtenerPorId(id);
        BodegaMapper.applyPatch(existente, body);
        BodegaEntity guardada = bodegaService.guardar(existente);
        return BodegaMapper.toDto(guardada);
    }

    // ==========================
    // DELETE /api/bodegas/{id}
    // ==========================
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN')")
    public void eliminar(@PathVariable Long id) {
        bodegaService.eliminar(id);
    }
}
