package com.vinops.clientes.controllers;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.vinops.clientes.dto.ClienteCreateUpdateDto;
import com.vinops.clientes.dto.ClienteDto;
import com.vinops.clientes.dto.ClientePatchDto;
import com.vinops.clientes.entities.ClienteEntity;
import com.vinops.clientes.entities.TipoCliente;
import com.vinops.clientes.mappers.ClienteMapper;
import com.vinops.clientes.services.ClienteService;

import jakarta.validation.Valid;

@RestController
@RequestMapping(
        path = "/api/{slug}/clientes",
        produces = MediaType.APPLICATION_JSON_VALUE
)
public class ClienteController {

    private final ClienteService clienteService;

    public ClienteController(ClienteService clienteService) {
        this.clienteService = clienteService;
    }

    // ==========================
    // GET /api/{slug}/clientes
    // (listado simple: solo activos)
    // ==========================
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','OPERARIO') and @accesoBodegaService.usuarioActualPuedeAccederABodega(#slug)")
    public List<ClienteDto> listar(@PathVariable("slug") String slug) {
        List<ClienteEntity> entities = clienteService.listarPorSlugBodega(slug);
        return ClienteMapper.toDtoList(entities);
    }

    // ==========================
    // 🔍 GET /api/{slug}/clientes/filtrado
    //
    // Parámetros (todos opcionales):
    //  - tipo=PROFESIONAL|PARTICULAR
    //  - activos=true|false (null = ambos)
    //  - q=texto  (nombre, cifNif, localidad, notas...)
    // ==========================
    @GetMapping("/filtrado")
    @PreAuthorize("hasAnyRole('ADMIN','OPERARIO') and @accesoBodegaService.usuarioActualPuedeAccederABodega(#slug)")
    public List<ClienteDto> listarFiltrado(
            @PathVariable("slug") String slug,
            @RequestParam(name = "tipo", required = false) TipoCliente tipo,
            @RequestParam(name = "activos", required = false) Boolean activos,
            @RequestParam(name = "q", required = false) String q
    ) {
        List<ClienteEntity> entities =
                clienteService.listarFiltrado(slug, tipo, activos, q);
        return ClienteMapper.toDtoList(entities);
    }

    // ==========================
    // GET /api/{slug}/clientes/{id}
    // ==========================
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','OPERARIO') and @accesoBodegaService.usuarioActualPuedeAccederABodega(#slug)")
    public ClienteDto obtenerPorId(
            @PathVariable("slug") String slug,
            @PathVariable("id") Long id
    ) {
        ClienteEntity entity = clienteService.obtenerPorIdYSlug(slug, id);
        return ClienteMapper.toDto(entity);
    }

    // ==========================
    // POST /api/{slug}/clientes
    // ==========================
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN') and @accesoBodegaService.usuarioActualPuedeAccederABodega(#slug)")
    public ClienteDto crear(
            @PathVariable("slug") String slug,
            @Valid @RequestBody ClienteCreateUpdateDto body
    ) {
        ClienteEntity nueva = ClienteMapper.fromCreate(body);
        ClienteEntity guardada = clienteService.crearParaBodega(slug, nueva);
        return ClienteMapper.toDto(guardada);
    }

    // ==========================
    // PUT /api/{slug}/clientes/{id}
    // ==========================
    @PutMapping(path = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('ADMIN') and @accesoBodegaService.usuarioActualPuedeAccederABodega(#slug)")
    public ClienteDto actualizar(
            @PathVariable("slug") String slug,
            @PathVariable("id") Long id,
            @Valid @RequestBody ClienteCreateUpdateDto body
    ) {
        ClienteEntity existente = clienteService.obtenerPorIdYSlug(slug, id);
        ClienteMapper.applyUpdate(existente, body);
        ClienteEntity guardado = clienteService.guardar(existente);
        return ClienteMapper.toDto(guardado);
    }

    // ==========================
    // PATCH /api/{slug}/clientes/{id}
    // (PATCH genérico parcial)
    // ==========================
    @PatchMapping(path = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('ADMIN') and @accesoBodegaService.usuarioActualPuedeAccederABodega(#slug)")
    public ClienteDto patch(
            @PathVariable("slug") String slug,
            @PathVariable("id") Long id,
            @Valid @RequestBody ClientePatchDto body
    ) {
        ClienteEntity existente = clienteService.obtenerPorIdYSlug(slug, id);
        ClienteMapper.applyPatch(existente, body);
        ClienteEntity guardado = clienteService.guardar(existente);
        return ClienteMapper.toDto(guardado);
    }

    // ==========================
    // PATCH /api/{slug}/clientes/{id}/desactivar
    // (acción de dominio: baja lógica)
    // ==========================
    @PatchMapping("/{id}/desactivar")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN') and @accesoBodegaService.usuarioActualPuedeAccederABodega(#slug)")
    public void desactivar(
            @PathVariable("slug") String slug,
            @PathVariable("id") Long id
    ) {
        clienteService.desactivarParaBodega(slug, id);
    }
}
