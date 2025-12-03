package com.vinops.comercial.services;

import java.util.List;
import java.util.NoSuchElementException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.vinops.comercial.entities.EntregaEntity;
import com.vinops.comercial.entities.EstadoEntrega;
import com.vinops.comercial.entities.LineaEntregaEntity;
import com.vinops.comercial.repositories.LineaEntregaRepository;
import com.vinops.inventario.entities.LoteEntity;
import com.vinops.inventario.entities.ProductoEntity;
import com.vinops.inventario.entities.TipoProducto;
import com.vinops.inventario.repositories.LoteRepository;
import com.vinops.inventario.repositories.ProductoRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class LineaEntregaService {

    private final LineaEntregaRepository lineaRepo;
    private final EntregaService entregaService;
    private final ProductoRepository productoRepository;
    private final LoteRepository loteRepository;

    // ===== LECTURAS =====

    public List<LineaEntregaEntity> listarPorEntrega(String slugBodega, Long entregaId) {
        EntregaEntity entrega = entregaService.obtenerPorIdYSlug(slugBodega, entregaId);
        return lineaRepo.findByEntrega_Id(entrega.getId());
    }

    public LineaEntregaEntity obtenerPorId(
            String slugBodega,
            Long entregaId,
            Long lineaId
    ) {
        EntregaEntity entrega = entregaService.obtenerPorIdYSlug(slugBodega, entregaId);

        return lineaRepo.findByIdAndEntrega_Id(lineaId, entrega.getId())
                .orElseThrow(() -> new NoSuchElementException(
                        "Línea no encontrada para id " + lineaId +
                        " en la entrega " + entregaId
                ));
    }

    // ===== ESCRITURAS =====

    @Transactional
    public LineaEntregaEntity crearLinea(
            String slugBodega,
            Long entregaId,
            Long productoId,
            Long loteId,
            LineaEntregaEntity datos
    ) {
        EntregaEntity entrega = entregaService.obtenerPorIdYSlug(slugBodega, entregaId);

        if (entrega.getEstado() != EstadoEntrega.BORRADOR) {
            throw new IllegalArgumentException("Solo se pueden modificar líneas de entregas en BORRADOR");
        }

        // AQUÍ LA REGLA NUEVA: no permitir 0
        if (datos.getCantidadBotellas() == null || datos.getCantidadBotellas() == 0) {
            throw new IllegalArgumentException("La cantidad de botellas debe ser distinta de cero");
        }

        ProductoEntity producto = productoRepository.findById(productoId)
                .orElseThrow(() -> new NoSuchElementException("Producto no encontrado: " + productoId));

        if (producto.getTipoProducto() != TipoProducto.VINO) {
            throw new IllegalArgumentException("Solo se pueden crear líneas para productos de tipo VINO");
        }

        LoteEntity lote = loteRepository.findById(loteId)
                .orElseThrow(() -> new NoSuchElementException("Lote no encontrado: " + loteId));

        if (!producto.getBodega().getId().equals(entrega.getBodega().getId())
                || !lote.getBodega().getId().equals(entrega.getBodega().getId())) {
            throw new IllegalArgumentException("Producto y lote deben pertenecer a la misma bodega que la entrega");
        }

        if (!lote.getProducto().getId().equals(producto.getId())) {
            throw new IllegalArgumentException("El lote no pertenece al producto indicado");
        }

        datos.setId(null);
        datos.setEntrega(entrega);
        datos.setProducto(producto);
        datos.setLote(lote);

        return lineaRepo.save(datos);
    }

    @Transactional
    public LineaEntregaEntity actualizarLinea(
            String slugBodega,
            Long entregaId,
            Long lineaId,
            LineaEntregaEntity datos
    ) {
        EntregaEntity entrega = entregaService.obtenerPorIdYSlug(slugBodega, entregaId);

        if (entrega.getEstado() != EstadoEntrega.BORRADOR) {
            throw new IllegalArgumentException("Solo se pueden modificar líneas de entregas en BORRADOR");
        }

        LineaEntregaEntity existente = obtenerPorId(slugBodega, entregaId, lineaId);

        //Y AQUÍ TAMBIÉN
        if (datos.getCantidadBotellas() == null || datos.getCantidadBotellas() == 0) {
            throw new IllegalArgumentException("La cantidad de botellas debe ser distinta de cero");
        }

        existente.setCantidadBotellas(datos.getCantidadBotellas());
        existente.setPrecioBotellaAplicado(datos.getPrecioBotellaAplicado());

        return lineaRepo.save(existente);
    }
    
    @Transactional
    public void registrarDevolucion(
            String slugBodega,
            Long entregaId,
            Long productoId,
            Long loteId,
            int cantidadDevuelta
    ) {
        if (cantidadDevuelta <= 0) {
            throw new IllegalArgumentException("La cantidad devuelta debe ser mayor que 0");
        }

        // 1) Cargar la entrega y comprobar estado
        EntregaEntity entrega = entregaService.obtenerPorIdYSlug(slugBodega, entregaId);

        if (entrega.getEstado() != EstadoEntrega.ENTREGADO) {
            throw new IllegalArgumentException(
                    "Solo se pueden registrar devoluciones sobre entregas en estado ENTREGADO"
            );
        }

        // 2) Buscar la línea original (mismo vino + lote)
        LineaEntregaEntity lineaBase = lineaRepo
                .findByEntrega_IdAndProducto_IdAndLote_Id(
                        entrega.getId(),
                        productoId,
                        loteId
                )
                .orElseThrow(() -> new IllegalArgumentException(
                        "No existe ninguna línea para ese vino y lote en esta entrega"
                ));

        int cantidadActual = lineaBase.getCantidadBotellas() != null
                ? lineaBase.getCantidadBotellas()
                : 0;

        if (cantidadDevuelta > cantidadActual) {
            throw new IllegalArgumentException(
                    "No se puede devolver más botellas de las que se entregaron en la línea"
            );
        }

        // 3) Actualizar la cantidad de la línea (o eliminarla si queda a 0)
        int nuevaCantidad = cantidadActual - cantidadDevuelta;

        if (nuevaCantidad == 0) {
            lineaRepo.delete(lineaBase);
        } else {
            lineaBase.setCantidadBotellas(nuevaCantidad);
            lineaRepo.save(lineaBase);
        }

        // 4) Devolver stock al lote
        LoteEntity lote = lineaBase.getLote();

        int disponibles = lote.getBotellasDisponibles() != null
                ? lote.getBotellasDisponibles()
                : 0;

        lote.setBotellasDisponibles(disponibles + cantidadDevuelta);
        // Dentro de la @Transactional, JPA se encarga del save del lote
    }


    @Transactional
    public void eliminarLinea(String slugBodega, Long entregaId, Long lineaId) {
        EntregaEntity entrega = entregaService.obtenerPorIdYSlug(slugBodega, entregaId);

        if (entrega.getEstado() != EstadoEntrega.BORRADOR) {
            throw new IllegalArgumentException("Solo se pueden eliminar líneas de entregas en BORRADOR");
        }

        LineaEntregaEntity existente = obtenerPorId(slugBodega, entregaId, lineaId);
        lineaRepo.delete(existente);
    }
}
