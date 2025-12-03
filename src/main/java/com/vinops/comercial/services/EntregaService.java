package com.vinops.comercial.services;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.vinops.bodega.entities.BodegaEntity;
import com.vinops.bodega.services.BodegaService;
import com.vinops.clientes.entities.ClienteEntity;
import com.vinops.clientes.repositories.ClienteRepository;
import com.vinops.comercial.entities.EntregaEmpaquetadoEntity;
import com.vinops.comercial.entities.EntregaEntity;
import com.vinops.comercial.entities.EstadoEntrega;
import com.vinops.comercial.entities.LineaEntregaEntity;
import com.vinops.comercial.repositories.EntregaEmpaquetadoRepository;
import com.vinops.comercial.repositories.EntregaRepository;
import com.vinops.comercial.repositories.LineaEntregaRepository;
import com.vinops.inventario.entities.ConfigEmpaquetadoEntity;
import com.vinops.inventario.entities.LoteEntity;
import com.vinops.inventario.entities.ProductoEntity;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class EntregaService {

    private final EntregaRepository entregaRepository;
    private final BodegaService bodegaService;
    private final ClienteRepository clienteRepository;
    private final LineaEntregaRepository lineaEntregaRepository;
    private final EntregaEmpaquetadoRepository entregaEmpaquetadoRepository;
    private final EntregaN8nNotifier entregaN8nNotifier;
    // ===== LECTURAS =====

    public List<EntregaEntity> listarPorSlugBodega(String slugBodega) {
        BodegaEntity bodega = bodegaService.obtenerPorSlug(slugBodega);
        return entregaRepository.findByBodega_Id(bodega.getId());
    }

    public EntregaEntity obtenerPorIdYSlug(String slugBodega, Long entregaId) {
        BodegaEntity bodega = bodegaService.obtenerPorSlug(slugBodega);

        return entregaRepository.findByIdAndBodega_Id(entregaId, bodega.getId())
                .orElseThrow(() -> new NoSuchElementException(
                        "Entrega no encontrada para id " + entregaId +
                                " en la bodega " + slugBodega));
    }

    /**
     * Listado avanzado con filtros:
     * - estado: BORRADOR / CONFIRMADO / ENTREGADO / ANULADO (null = todos)
     * - clienteId: id de cliente (null = todos)
     * - desde / hasta: rango de fechas (LocalDate)
     * - soloConPrecios:
     * true = solo entregas con conPrecios = true
     * null/false = no filtra por precios
     * - search (q): texto libre en numeroAlbaran, nombre cliente u observaciones
     */
    public List<EntregaEntity> listarFiltrado(
            String slugBodega,
            EstadoEntrega estado,
            Long clienteId,
            LocalDate desde,
            LocalDate hasta,
            Boolean soloConPrecios,
            String search) {
        // Base: todas las entregas de la bodega
        List<EntregaEntity> base = listarPorSlugBodega(slugBodega);

        String searchNorm = (search != null) ? search.trim().toLowerCase() : null;

        return base.stream()
                // filtro por estado
                .filter(e -> estado == null || e.getEstado() == estado)
                // filtro por cliente
                .filter(e -> {
                    if (clienteId == null)
                        return true;
                    return e.getCliente() != null &&
                            e.getCliente().getId() != null &&
                            e.getCliente().getId().equals(clienteId);
                })
                // filtro por rango de fechas (trabajamos con LocalDate)
                .filter(e -> {
                    if (desde == null && hasta == null)
                        return true;
                    if (e.getFecha() == null)
                        return false;

                    LocalDate f = e.getFecha().toLocalDate();

                    if (desde != null && f.isBefore(desde))
                        return false;
                    if (hasta != null && f.isAfter(hasta))
                        return false;
                    return true;
                })
                // filtro soloConPrecios
                .filter(e -> {
                    if (soloConPrecios == null || !soloConPrecios)
                        return true;
                    return e.isConPrecios();
                })
                // filtro texto libre
                .filter(e -> {
                    if (searchNorm == null || searchNorm.isEmpty())
                        return true;
                    return matchesSearch(e, searchNorm);
                })
                .toList();
    }

    private boolean matchesSearch(EntregaEntity e, String s) {
        if (e.getNumeroAlbaran() != null &&
                e.getNumeroAlbaran().toLowerCase().contains(s)) {
            return true;
        }
        if (e.getObservaciones() != null &&
                e.getObservaciones().toLowerCase().contains(s)) {
            return true;
        }
        if (e.getCliente() != null &&
                e.getCliente().getNombre() != null &&
                e.getCliente().getNombre().toLowerCase().contains(s)) {
            return true;
        }
        return false;
    }

    // ===== ESCRITURAS CABECERA =====

    @Transactional
    public EntregaEntity crearBorrador(String slugBodega, Long clienteId, EntregaEntity datos) {
        BodegaEntity bodega = bodegaService.obtenerPorSlug(slugBodega);

        ClienteEntity cliente = clienteRepository.findById(clienteId)
                .orElseThrow(() -> new NoSuchElementException(
                        "Cliente no encontrado: " + clienteId));

        if (!cliente.getBodega().getId().equals(bodega.getId())) {
            throw new IllegalArgumentException(
                    "El cliente no pertenece a la bodega " + slugBodega);
        }

        datos.setId(null);
        datos.setBodega(bodega);
        datos.setCliente(cliente);
        datos.setEstado(EstadoEntrega.BORRADOR);
        datos.setNumeroAlbaran(null); // se asignará al confirmar

        return entregaRepository.save(datos);
    }

    @Transactional
    public EntregaEntity actualizarBorrador(String slugBodega, Long entregaId, EntregaEntity datosActualizados) {
        EntregaEntity existente = obtenerPorIdYSlug(slugBodega, entregaId);

        if (existente.getEstado() != EstadoEntrega.BORRADOR) {
            throw new IllegalArgumentException("Solo se pueden modificar entregas en estado BORRADOR");
        }

        existente.setCliente(datosActualizados.getCliente());
        existente.setFecha(datosActualizados.getFecha());
        existente.setConPrecios(datosActualizados.isConPrecios());
        existente.setObservaciones(datosActualizados.getObservaciones());

        return entregaRepository.save(existente);
    }

    @Transactional
    public EntregaEntity patchBorrador(String slugBodega, Long entregaId, EntregaEntity cambios) {
        EntregaEntity existente = obtenerPorIdYSlug(slugBodega, entregaId);

        if (existente.getEstado() != EstadoEntrega.BORRADOR) {
            throw new IllegalArgumentException("Solo se pueden modificar entregas en estado BORRADOR");
        }

        if (cambios.getCliente() != null) {
            existente.setCliente(cambios.getCliente());
        }
        if (cambios.getFecha() != null) {
            existente.setFecha(cambios.getFecha());
        }
        existente.setConPrecios(cambios.isConPrecios());
        if (cambios.getObservaciones() != null) {
            existente.setObservaciones(cambios.getObservaciones());
        }

        return entregaRepository.save(existente);
    }

    // =========================================
    // CONFIRMAR ENTREGA: MOVER STOCK (VINO + EMPAQUETADO) Y FIJAR ESTADO
    // =========================================
    @Transactional
    public EntregaEntity confirmarEntrega(String slugBodega, Long entregaId) {
        // 1) Resolver bodega por slug
        BodegaEntity bodega = bodegaService.obtenerPorSlug(slugBodega);

        // 2) Cargar entrega de esa bodega
        EntregaEntity entrega = entregaRepository.findByIdAndBodega_Id(entregaId, bodega.getId())
                .orElseThrow(() -> new NoSuchElementException(
                        "Entrega no encontrada para id " + entregaId +
                                " en la bodega " + slugBodega));

        // 3) Solo se puede confirmar si está en BORRADOR
        if (entrega.getEstado() != EstadoEntrega.BORRADOR) {
            throw new IllegalArgumentException("Solo se pueden confirmar entregas en estado BORRADOR");
        }

        // 4) Cargar todas las líneas de la entrega (vino)
        List<LineaEntregaEntity> lineas = lineaEntregaRepository.findByEntrega_Id(entrega.getId());

        if (lineas.isEmpty()) {
            throw new IllegalArgumentException("No se puede confirmar una entrega sin líneas de vino");
        }

        // 5) Agrupar consumo por Lote (puede haber varias líneas del mismo lote)
        Map<LoteEntity, Integer> consumoPorLote = new HashMap<>();

        for (LineaEntregaEntity linea : lineas) {
            LoteEntity lote = linea.getLote();
            int cantidad = linea.getCantidadBotellas(); // >0 venta, <0 devolución

            consumoPorLote.merge(lote, cantidad, Integer::sum);
        }

        // 6) Comprobar stock de cada lote (solo para consumos positivos)
        for (Map.Entry<LoteEntity, Integer> entry : consumoPorLote.entrySet()) {
            LoteEntity lote = entry.getKey();
            int cantidadTotal = entry.getValue();

            // Si la cantidad total <= 0, no nos preocupa (devuelve stock o no mueve)
            if (cantidadTotal <= 0) {
                continue;
            }

            int disponibles = lote.getBotellasDisponibles() != null
                    ? lote.getBotellasDisponibles()
                    : 0;

            // Reservas de otros borradores para este lote
            int reservadoOtros = calcularReservadoOtros(bodega, lote, entrega.getId());

            int stockEfectivo = disponibles - reservadoOtros;

            if (stockEfectivo < cantidadTotal) {
                throw new IllegalArgumentException(
                        "No hay stock suficiente en el lote " + lote.getCodLote() +
                                " (disponibles " + disponibles +
                                ", reservadas en otros borradores " + reservadoOtros +
                                ", intentas consumir " + cantidadTotal + ")");
            }
        }

        // 7) Aplicar movimientos en lotes: restar o sumar al stock de cada lote
        for (LineaEntregaEntity linea : lineas) {
            LoteEntity lote = linea.getLote();
            int cantidad = linea.getCantidadBotellas();

            int disponibles = lote.getBotellasDisponibles() != null
                    ? lote.getBotellasDisponibles()
                    : 0;

            // cantidad > 0 => venta (restamos stock)
            // cantidad < 0 => devolución (sumamos stock)
            int nuevoStock = disponibles - cantidad;

            lote.setBotellasDisponibles(nuevoStock);
            // No hace falta save explícito del lote: JPA lo persiste al hacer commit
        }

        // 8) Cargar líneas de empaquetado (cajas / estuches) usadas en esta entrega
        List<EntregaEmpaquetadoEntity> empaquetados = entregaEmpaquetadoRepository.findByEntrega_Id(entrega.getId());

        // 9) Comprobar stock de material de empaquetado
        for (EntregaEmpaquetadoEntity ee : empaquetados) {
            ConfigEmpaquetadoEntity config = ee.getConfigEmpaquetado();
            if (config == null || config.getCajaMaterial() == null) {
                throw new IllegalArgumentException("La configuración de empaquetado no tiene caja asociada");
            }

            ProductoEntity caja = config.getCajaMaterial();
            int stockActual = caja.getStockUnidades() != null ? caja.getStockUnidades() : 0;
            int cantidadCajas = ee.getCantidadCajas() != null ? ee.getCantidadCajas() : 0;

            if (cantidadCajas <= 0) {
                continue;
            }

            if (stockActual < cantidadCajas) {
                throw new IllegalArgumentException(
                        "No hay stock suficiente del material de empaquetado '" + caja.getNombre() +
                                "' (disponibles " + stockActual +
                                ", intentas consumir " + cantidadCajas + " unidades de caja/estuche)");
            }
        }

        // 10) Descontar stock de material de empaquetado
        for (EntregaEmpaquetadoEntity ee : empaquetados) {
            ConfigEmpaquetadoEntity config = ee.getConfigEmpaquetado();
            if (config == null || config.getCajaMaterial() == null) {
                continue;
            }

            ProductoEntity caja = config.getCajaMaterial();
            int stockActual = caja.getStockUnidades() != null ? caja.getStockUnidades() : 0;
            int cantidadCajas = ee.getCantidadCajas() != null ? ee.getCantidadCajas() : 0;

            int nuevoStockMaterial = stockActual - cantidadCajas;
            caja.setStockUnidades(nuevoStockMaterial);
        }

        // 11) Generar número de albarán si no tiene
        if (entrega.getNumeroAlbaran() == null || entrega.getNumeroAlbaran().isBlank()) {
            String numero = generarNumeroAlbaran(bodega);
            entrega.setNumeroAlbaran(numero);
        }

        // 12) Cambiar estado a CONFIRMADO
        entrega.setEstado(EstadoEntrega.CONFIRMADO);

        // 13) Devolver la entrega actualizada
        return entrega;
    }

    // =========================================
    // MARCAR ENTREGA COMO ENTREGADA (SIN TOCAR STOCK)
    // =========================================
    @Transactional
    public EntregaEntity marcarEntregado(String slugBodega, Long entregaId) {
        // 1) Resolver bodega por slug
        BodegaEntity bodega = bodegaService.obtenerPorSlug(slugBodega);

        // 2) Buscar la entrega en esa bodega
        EntregaEntity entrega = entregaRepository.findByIdAndBodega_Id(entregaId, bodega.getId())
                .orElseThrow(() -> new NoSuchElementException(
                        "Entrega no encontrada para id " + entregaId +
                                " en la bodega " + slugBodega));

        // 3) Solo se puede marcar ENTREGADO si está CONFIRMADO
        if (entrega.getEstado() != EstadoEntrega.CONFIRMADO) {
            throw new IllegalArgumentException(
                    "Solo se pueden marcar como ENTREGADO las entregas en estado CONFIRMADO");
        }

        // 4) Cambiar estado a ENTREGADO
        entrega.setEstado(EstadoEntrega.ENTREGADO);

        // 5) Notificar a n8n (si hay URL configurada)
        entregaN8nNotifier.notificarEntregaEntregada(bodega, entrega);

        return entrega;
    }

    // =========================================
    // MÉTODO PRIVADO: GENERAR NÚMERO DE ALBARÁN
    // =========================================
    private String generarNumeroAlbaran(BodegaEntity bodega) {
        int year = LocalDate.now().getYear();
        String prefix = "ALB-" + year + "-"; // Ej: "ALB-2025-"

        Optional<EntregaEntity> ultimaOpt = entregaRepository
                .findFirstByBodega_IdAndNumeroAlbaranStartingWithOrderByNumeroAlbaranDesc(
                        bodega.getId(),
                        prefix);

        int siguienteNumero = 1;

        if (ultimaOpt.isPresent()) {
            String ultimo = ultimaOpt.get().getNumeroAlbaran(); // ej: "ALB-2025-0007"
            String[] partes = ultimo.split("-");
            if (partes.length == 3) {
                try {
                    int num = Integer.parseInt(partes[2]);
                    siguienteNumero = num + 1;
                } catch (NumberFormatException ignore) {
                    // Si no se puede parsear, dejamos siguienteNumero = 1
                }
            }
        }

        return prefix + String.format("%04d", siguienteNumero); // ALB-2025-0008
    }

    // =========================================
    // ANULAR ENTREGA (REVERSA STOCK VINO + EMPAQUETADO SI HACE FALTA)
    // =========================================
    @Transactional
    public EntregaEntity anularEntrega(String slugBodega, Long entregaId) {
        // 1) Obtener la entrega y comprobar que pertenece a la bodega
        EntregaEntity entrega = obtenerPorIdYSlug(slugBodega, entregaId);

        // 2) Evitar anular dos veces
        if (entrega.getEstado() == EstadoEntrega.ANULADO) {
            throw new IllegalArgumentException("La entrega ya está anulada");
        }

        // 3) Si está en BORRADOR → solo cambio de estado, sin tocar stock
        if (entrega.getEstado() == EstadoEntrega.BORRADOR) {
            entrega.setEstado(EstadoEntrega.ANULADO);
            return entrega;
        }

        // 4) Si está en CONFIRMADO → hay que revertir stock (vino + empaquetado)
        if (entrega.getEstado() == EstadoEntrega.CONFIRMADO) {

            // 4.1) Revertir stock de vino (lotes)
            List<LineaEntregaEntity> lineas = lineaEntregaRepository.findByEntrega_Id(entrega.getId());

            if (lineas.isEmpty()) {
                throw new IllegalArgumentException("No se puede anular una entrega sin líneas");
            }

            for (LineaEntregaEntity linea : lineas) {
                LoteEntity lote = linea.getLote();
                int cantidad = linea.getCantidadBotellas();

                Integer disponibles = lote.getBotellasDisponibles();
                if (disponibles == null) {
                    disponibles = 0;
                }

                // En confirmar hacíamos: nuevos = disponibles - cantidad
                // Para deshacerlo, sumamos la cantidad
                int nuevoStock = disponibles + cantidad;

                lote.setBotellasDisponibles(nuevoStock);
            }

            // 4.2) Revertir stock de material de empaquetado (cajas / estuches)
            List<EntregaEmpaquetadoEntity> empaquetados = entregaEmpaquetadoRepository
                    .findByEntrega_Id(entrega.getId());

            for (EntregaEmpaquetadoEntity ee : empaquetados) {
                ConfigEmpaquetadoEntity config = ee.getConfigEmpaquetado();
                if (config == null || config.getCajaMaterial() == null) {
                    continue;
                }

                ProductoEntity caja = config.getCajaMaterial();
                Integer disponibles = caja.getStockUnidades();
                if (disponibles == null) {
                    disponibles = 0;
                }

                int cantidadCajas = ee.getCantidadCajas() != null ? ee.getCantidadCajas() : 0;

                int nuevoStockMaterial = disponibles + cantidadCajas;
                caja.setStockUnidades(nuevoStockMaterial);
            }

            entrega.setEstado(EstadoEntrega.ANULADO);

            return entrega;
        }

        // 5) Otros estados no se pueden anular (ENTREGADO, etc.)
        throw new IllegalArgumentException(
                "No se puede anular una entrega en estado " + entrega.getEstado());
    }

    /**
     * Calcula cuántas botellas de un lote están reservadas
     * en OTRAS entregas BORRADOR de la misma bodega.
     *
     * No cuenta:
     * - Devoluciones (cantidades negativas).
     * - Las líneas de la propia entrega que estamos confirmando.
     */
    private int calcularReservadoOtros(BodegaEntity bodega, LoteEntity lote, Long entregaActualId) {

        // Todas las líneas BORRADOR de ese lote en esa bodega
        List<LineaEntregaEntity> lineasBorrador = lineaEntregaRepository
                .findByEntrega_Bodega_IdAndEntrega_EstadoAndLote_Id(
                        bodega.getId(),
                        EstadoEntrega.BORRADOR,
                        lote.getId());

        int totalReservado = 0;

        for (LineaEntregaEntity linea : lineasBorrador) {

            // Saltamos las líneas de la propia entrega que estoy confirmando
            if (linea.getEntrega().getId().equals(entregaActualId)) {
                continue;
            }

            Integer cantidad = linea.getCantidadBotellas();
            // Solo reservan las líneas con cantidad positiva (ventas)
            if (cantidad != null && cantidad > 0) {
                totalReservado += cantidad;
            }
        }

        return totalReservado;
    }

}
