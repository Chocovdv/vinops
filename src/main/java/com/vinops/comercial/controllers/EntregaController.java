package com.vinops.comercial.controllers;

import java.time.LocalDate;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.vinops.clientes.entities.ClienteEntity;
import com.vinops.clientes.repositories.ClienteRepository;
import com.vinops.comercial.dto.EntregaCreateUpdateDto;
import com.vinops.comercial.dto.EntregaDto;
import com.vinops.comercial.dto.EntregaPatchDto;
import com.vinops.comercial.entities.EntregaEntity;
import com.vinops.comercial.entities.EstadoEntrega;
import com.vinops.comercial.mappers.EntregaMapper;
import com.vinops.comercial.services.EntregaService;

import jakarta.validation.Valid;

@RestController
@RequestMapping(
        path = "/api/{slug}/comercial/entregas",
        produces = MediaType.APPLICATION_JSON_VALUE
)
public class EntregaController {

    private final EntregaService entregaService;
    private final ClienteRepository clienteRepository;

    public EntregaController(EntregaService entregaService, ClienteRepository clienteRepository) {
        this.entregaService = entregaService;
        this.clienteRepository = clienteRepository;
    }

    // ==========================
    // GET /api/{slug}/comercial/entregas
    // ==========================
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','OPERARIO') and @accesoBodegaService.usuarioActualPuedeAccederABodega(#slug)")
    public List<EntregaDto> listar(@PathVariable("slug") String slug) {
        return EntregaMapper.toDtoList(entregaService.listarPorSlugBodega(slug));
    }

    // ==========================
    // GET /api/{slug}/comercial/entregas/filtrado
    // ==========================
    @GetMapping("/filtrado")
    @PreAuthorize("hasAnyRole('ADMIN','OPERARIO') and @accesoBodegaService.usuarioActualPuedeAccederABodega(#slug)")
    public List<EntregaDto> listarFiltrado(
            @PathVariable("slug") String slug,
            @RequestParam(name = "estado", required = false) EstadoEntrega estado,
            @RequestParam(name = "clienteId", required = false) Long clienteId,
            @RequestParam(name = "desde", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(name = "hasta", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
            @RequestParam(name = "soloConPrecios", required = false) Boolean soloConPrecios,
            @RequestParam(name = "q", required = false) String q
    ) {
        List<EntregaEntity> entities = entregaService.listarFiltrado(
                slug,
                estado,
                clienteId,
                desde,
                hasta,
                soloConPrecios,
                q
        );
        return EntregaMapper.toDtoList(entities);
    }

    // ==========================
    // GET /api/{slug}/comercial/entregas/{id}
    // ==========================
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','OPERARIO') and @accesoBodegaService.usuarioActualPuedeAccederABodega(#slug)")
    public EntregaDto obtenerPorId(
            @PathVariable("slug") String slug,
            @PathVariable("id") Long id
    ) {
        EntregaEntity e = entregaService.obtenerPorIdYSlug(slug, id);
        return EntregaMapper.toDto(e);
    }

    
    
    // ==========================
    // POST /api/{slug}/comercial/entregas
    // Crea una entrega en estado BORRADOR
    // ==========================
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('ADMIN','OPERARIO') and @accesoBodegaService.usuarioActualPuedeAccederABodega(#slug)")
    public EntregaDto crear(
            @PathVariable("slug") String slug,
            @Valid @RequestBody EntregaCreateUpdateDto body
    ) {
        ClienteEntity cliente = clienteRepository.findById(body.clienteId())
                .orElseThrow(() -> new java.util.NoSuchElementException(
                        "Cliente no encontrado: " + body.clienteId()
                ));

        EntregaEntity nueva = new EntregaEntity();
        EntregaMapper.applyCreate(nueva, body, cliente);

        EntregaEntity guardada = entregaService.crearBorrador(slug, body.clienteId(), nueva);
        return EntregaMapper.toDto(guardada);
    }

    // ==========================
    // PUT /api/{slug}/comercial/entregas/{id}
    // ==========================
    @PutMapping(path = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasAnyRole('ADMIN','OPERARIO') and @accesoBodegaService.usuarioActualPuedeAccederABodega(#slug)")
    public EntregaDto actualizar(
            @PathVariable("slug") String slug,
            @PathVariable("id") Long id,
            @Valid @RequestBody EntregaCreateUpdateDto body
    ) {
        ClienteEntity cliente = clienteRepository.findById(body.clienteId())
                .orElseThrow(() -> new java.util.NoSuchElementException(
                        "Cliente no encontrado: " + body.clienteId()
                ));

        EntregaEntity existente = entregaService.obtenerPorIdYSlug(slug, id);

        EntregaMapper.applyUpdate(existente, body, cliente);

        EntregaEntity guardada = entregaService.actualizarBorrador(slug, id, existente);
        return EntregaMapper.toDto(guardada);
    }

    // ==========================
    // PATCH /api/{slug}/comercial/entregas/{id}
    // ==========================
    @PatchMapping(path = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasAnyRole('ADMIN','OPERARIO') and @accesoBodegaService.usuarioActualPuedeAccederABodega(#slug)")
    public EntregaDto patch(
            @PathVariable("slug") String slug,
            @PathVariable("id") Long id,
            @Valid @RequestBody EntregaPatchDto body
    ) {
        EntregaEntity existente = entregaService.obtenerPorIdYSlug(slug, id);

        ClienteEntity cliente = null;
        if (body.clienteId() != null) {
            cliente = clienteRepository.findById(body.clienteId())
                    .orElseThrow(() -> new java.util.NoSuchElementException(
                            "Cliente no encontrado: " + body.clienteId()
                    ));
        }

        EntregaMapper.applyPatch(existente, body, cliente);
        EntregaEntity guardada = entregaService.patchBorrador(slug, id, existente);
        return EntregaMapper.toDto(guardada);
    }

    // ==========================
    // POST /api/{slug}/comercial/entregas/{id}/confirmar
    // CONFIRMAR ENTREGA (mover stock y fijar albarán)
    // ==========================
    @PostMapping("/{id}/confirmar")
    @PreAuthorize("hasRole('ADMIN') and @accesoBodegaService.usuarioActualPuedeAccederABodega(#slug)")
    public EntregaDto confirmarEntrega(
            @PathVariable("slug") String slug,
            @PathVariable("id") Long id
    ) {
        EntregaEntity confirmada = entregaService.confirmarEntrega(slug, id);
        return EntregaMapper.toDto(confirmada);
    }

    // ==========================
    // POST /api/{slug}/comercial/entregas/{id}/anular
    // ANULAR ENTREGA (revertir stock si procede)
    // ==========================
    @PostMapping("/{id}/anular")
    @PreAuthorize("hasRole('ADMIN') and @accesoBodegaService.usuarioActualPuedeAccederABodega(#slug)")
    public EntregaDto anularEntrega(
            @PathVariable("slug") String slug,
            @PathVariable("id") Long id
    ) {
        EntregaEntity anulada = entregaService.anularEntrega(slug, id);
        return EntregaMapper.toDto(anulada);
    }

    // ==========================
    // POST /api/{slug}/comercial/entregas/{id}/marcar-entregado
    // MARCAR ENTREGA COMO ENTREGADA
    // ==========================
    @PostMapping("/{id}/marcar-entregado")
    @PreAuthorize("hasRole('ADMIN') and @accesoBodegaService.usuarioActualPuedeAccederABodega(#slug)")
    public EntregaDto marcarEntregado(
            @PathVariable("slug") String slug,
            @PathVariable("id") Long id
    ) {
        EntregaEntity entregada = entregaService.marcarEntregado(slug, id);
        return EntregaMapper.toDto(entregada);
    }
}
