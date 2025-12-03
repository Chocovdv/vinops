package com.vinops.clientes.services;

import java.util.List;
import java.util.NoSuchElementException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.vinops.bodega.entities.BodegaEntity;
import com.vinops.bodega.services.BodegaService;
import com.vinops.clientes.entities.ClienteEntity;
import com.vinops.clientes.entities.TipoCliente;
import com.vinops.clientes.repositories.ClienteRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ClienteService {

    private final ClienteRepository clienteRepository;
    private final BodegaService bodegaService;

    // ========= LECTURAS =========

    /**
     * Listado "simple": solo clientes activos de la bodega,
     * sin filtros avanzados.
     */
    public List<ClienteEntity> listarPorSlugBodega(String slugBodega) {
        BodegaEntity bodega = bodegaService.obtenerPorSlug(slugBodega);
        return clienteRepository.findByBodega_IdAndActivoTrue(bodega.getId());
    }

    public ClienteEntity obtenerPorIdYSlug(String slugBodega, Long clienteId) {
        BodegaEntity bodega = bodegaService.obtenerPorSlug(slugBodega);

        return clienteRepository.findByIdAndBodega_Id(clienteId, bodega.getId())
                .orElseThrow(() -> new NoSuchElementException(
                        "Cliente no encontrado para id " + clienteId +
                        " en la bodega con slug " + slugBodega
                ));
    }

    /**
     * Listado avanzado con filtros:
     * - tipo: PROFESIONAL / PARTICULAR (null = ambos)
     * - activos:
     *      true  = solo activos
     *      false = solo inactivos
     *      null  = activos + inactivos
     * - search: texto libre en nombre, cifNif, localidad, etc.
     */
    public List<ClienteEntity> listarFiltrado(
            String slugBodega,
            TipoCliente tipo,
            Boolean activos,
            String search
    ) {
        BodegaEntity bodega = bodegaService.obtenerPorSlug(slugBodega);

        // Base: todos los clientes (activos + inactivos) de la bodega
        List<ClienteEntity> base = clienteRepository.findByBodega_Id(bodega.getId());

        String searchNorm = (search != null) ? search.trim().toLowerCase() : null;

        return base.stream()
                // Filtro activo / inactivo
                .filter(c -> {
                    if (activos == null) return true;   // null = no filtra por activo
                    return activos ? c.isActivo() : !c.isActivo();
                })
                // Filtro por tipo PROFESIONAL / PARTICULAR
                .filter(c -> tipo == null || c.getTipo() == tipo)
                // Filtro texto libre
                .filter(c -> {
                    if (searchNorm == null || searchNorm.isEmpty()) return true;
                    return matchesSearch(c, searchNorm);
                })
                .toList();
    }

    private boolean matchesSearch(ClienteEntity c, String s) {
        if (c.getNombre() != null    && c.getNombre().toLowerCase().contains(s))    return true;
        if (c.getCifNif() != null    && c.getCifNif().toLowerCase().contains(s))    return true;
        if (c.getTelefono() != null  && c.getTelefono().toLowerCase().contains(s))  return true;
        if (c.getEmail() != null     && c.getEmail().toLowerCase().contains(s))     return true;
        if (c.getLocalidad() != null && c.getLocalidad().toLowerCase().contains(s)) return true;
        if (c.getProvincia() != null && c.getProvincia().toLowerCase().contains(s)) return true;
        if (c.getPais() != null      && c.getPais().toLowerCase().contains(s))      return true;
        if (c.getNotas() != null     && c.getNotas().toLowerCase().contains(s))     return true;
        return false;
    }

    // ========= ESCRITURAS =========

    @Transactional
    public ClienteEntity crearParaBodega(String slugBodega, ClienteEntity datos) {
        BodegaEntity bodega = bodegaService.obtenerPorSlug(slugBodega);

        datos.setId(null);
        datos.setBodega(bodega);
        // el campo activo, por defecto será true
        datos.setActivo(true);

        // validación de nombre único por bodega
        validarNombreUnicoPorBodega(datos);

        return clienteRepository.save(datos);
    }

    /**
     * Guarda un cliente existente (o nuevo si id == null).
     * Lo usamos desde PUT y PATCH, cuando ya hemos comprobado slug y cargado la entity.
     */
    @Transactional
    public ClienteEntity guardar(ClienteEntity cliente) {

        // validación de nombre único también en updates
        validarNombreUnicoPorBodega(cliente);

        return clienteRepository.save(cliente);
    }

    @Transactional
    public ClienteEntity actualizarParaBodega(String slugBodega, Long clienteId, ClienteEntity datos) {
        BodegaEntity bodega = bodegaService.obtenerPorSlug(slugBodega);

        ClienteEntity existente = clienteRepository.findByIdAndBodega_Id(clienteId, bodega.getId())
                .orElseThrow(() -> new NoSuchElementException(
                        "Cliente no encontrado para actualizar. id=" + clienteId +
                        ", bodega slug=" + slugBodega
                ));

        existente.setNombre(datos.getNombre());
        existente.setTipo(datos.getTipo());
        existente.setCifNif(datos.getCifNif());
        existente.setTelefono(datos.getTelefono());
        existente.setEmail(datos.getEmail());
        existente.setDireccion(datos.getDireccion());
        existente.setCp(datos.getCp());
        existente.setLocalidad(datos.getLocalidad());
        existente.setProvincia(datos.getProvincia());
        existente.setPais(datos.getPais());
        existente.setNotas(datos.getNotas());
        existente.setActivo(datos.isActivo());

        // también aquí, por si usas este método
        validarNombreUnicoPorBodega(existente);

        return clienteRepository.save(existente);
    }

    // Dar de baja al cliente (activo = false) dentro de la bodega del slug sin eliminarlo
    @Transactional
    public void desactivarParaBodega(String slugBodega, Long clienteId) {
        BodegaEntity bodega = bodegaService.obtenerPorSlug(slugBodega);

        ClienteEntity existente = clienteRepository.findByIdAndBodega_Id(clienteId, bodega.getId())
                .orElseThrow(() -> new NoSuchElementException(
                        "Cliente no encontrado para desactivar. id=" + clienteId +
                        ", bodega slug=" + slugBodega
                ));

        existente.setActivo(false);
        clienteRepository.save(existente);
    }

    // ========= VALIDACIÓN NOMBRE ÚNICO POR BODEGA =========

    private void validarNombreUnicoPorBodega(ClienteEntity cliente) {

        if (cliente.getBodega() == null || cliente.getBodega().getId() == null) {
            throw new IllegalArgumentException("El cliente debe tener una bodega asignada");
        }

        String nombre = cliente.getNombre();
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre del cliente es obligatorio");
        }

        clienteRepository.findByBodega_IdAndNombreIgnoreCase(
                        cliente.getBodega().getId(),
                        nombre
                )
                .ifPresent(other -> {
                    // Si estamos creando (id null) o es otro cliente distinto → error
                    if (cliente.getId() == null || !other.getId().equals(cliente.getId())) {
                        throw new IllegalArgumentException(
                                "Ya existe otro cliente con el nombre '" + nombre +
                                "' en esta bodega"
                        );
                    }
                });
    }
}
