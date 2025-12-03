package com.vinops.inventario.controllers;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.vinops.inventario.dto.ConfigEmpaquetadoCreateUpdateDto;
import com.vinops.inventario.dto.ConfigEmpaquetadoDto;
import com.vinops.inventario.dto.ConfigEmpaquetadoPatchDto;
import com.vinops.inventario.services.ConfigEmpaquetadoService;

import jakarta.validation.Valid;

@RestController
@RequestMapping(
        path = "/api/{slug}/inventario/config-empaquetado",
        produces = MediaType.APPLICATION_JSON_VALUE
)
public class ConfigEmpaquetadoController {

    private final ConfigEmpaquetadoService configService;

    public ConfigEmpaquetadoController(ConfigEmpaquetadoService configService) {
        this.configService = configService;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','OPERARIO')")
    public List<ConfigEmpaquetadoDto> findAll(@PathVariable String slug) {
        return configService.findAllBySlug(slug);
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public ConfigEmpaquetadoDto create(
            @PathVariable String slug,
            @Valid @RequestBody ConfigEmpaquetadoCreateUpdateDto dto) {
        return configService.create(slug, dto);
    }

    @PatchMapping(path = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('ADMIN')")
    public ConfigEmpaquetadoDto patch(
            @PathVariable String slug,
            @PathVariable Long id,
            @Valid @RequestBody ConfigEmpaquetadoPatchDto dto) {
        return configService.patch(slug, id, dto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN')")
    public void delete(
            @PathVariable String slug,
            @PathVariable Long id) {
        configService.delete(slug, id);
    }
}
