package com.vinops.inventario.services;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.vinops.inventario.dto.ConfigEmpaquetadoCreateUpdateDto;
import com.vinops.inventario.dto.ConfigEmpaquetadoDto;
import com.vinops.inventario.dto.ConfigEmpaquetadoPatchDto;
import com.vinops.inventario.entities.ConfigEmpaquetadoEntity;
import com.vinops.inventario.entities.ProductoEntity;
import com.vinops.inventario.mappers.ConfigEmpaquetadoMapper;
import com.vinops.inventario.repositories.ConfigEmpaquetadoRepository;
import com.vinops.inventario.repositories.ProductoRepository;

@Service
@Transactional
public class ConfigEmpaquetadoService {

    private final ConfigEmpaquetadoRepository configRepo;
    private final ProductoRepository productoRepo;
    private final ConfigEmpaquetadoMapper mapper;

    public ConfigEmpaquetadoService(
            ConfigEmpaquetadoRepository configRepo,
            ProductoRepository productoRepo,
            ConfigEmpaquetadoMapper mapper) {
        this.configRepo = configRepo;
        this.productoRepo = productoRepo;
        this.mapper = mapper;
    }

    // ===== LISTAR =====

    @Transactional(readOnly = true)
    public List<ConfigEmpaquetadoDto> findAllBySlug(String slug) {
        return configRepo.findAllByBodegaSlugIgnoreCase(slug)
                .stream()
                .map(mapper::toDto)
                .toList();
    }

    // ===== CREAR =====

    public ConfigEmpaquetadoDto create(
            String slug,
            ConfigEmpaquetadoCreateUpdateDto dto) {

        ProductoEntity caja = getAndCheckCaja(slug, dto.getCajaMaterialId());

        ConfigEmpaquetadoEntity entity = new ConfigEmpaquetadoEntity();
        entity.setCajaMaterial(caja);
        entity.setBotellasPorCaja(dto.getBotellasPorCaja());

        ConfigEmpaquetadoEntity saved = configRepo.save(entity);
        return mapper.toDto(saved);
    }

    // ===== PATCH =====

    public ConfigEmpaquetadoDto patch(
            String slug,
            Long id,
            ConfigEmpaquetadoPatchDto dto) {

        ConfigEmpaquetadoEntity entity = configRepo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Configuración de empaquetado no encontrada"));

        // Comprobamos que pertenece a la misma bodega
        if (entity.getCajaMaterial() == null ||
            entity.getCajaMaterial().getBodega() == null ||
            !slug.equalsIgnoreCase(entity.getCajaMaterial()
                    .getBodega()
                    .getSlug())) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Configuración de empaquetado no encontrada en esta bodega");
        }

        if (dto.getCajaMaterialId() != null) {
            ProductoEntity nuevaCaja = getAndCheckCaja(slug, dto.getCajaMaterialId());
            entity.setCajaMaterial(nuevaCaja);
        }

        if (dto.getBotellasPorCaja() != null) {
            entity.setBotellasPorCaja(dto.getBotellasPorCaja());
        }

        ConfigEmpaquetadoEntity saved = configRepo.save(entity);
        return mapper.toDto(saved);
    }

    // ===== ELIMINAR =====

    public void delete(String slug, Long id) {
        ConfigEmpaquetadoEntity entity = configRepo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Configuración de empaquetado no encontrada"));

        if (entity.getCajaMaterial() == null ||
            entity.getCajaMaterial().getBodega() == null ||
            !slug.equalsIgnoreCase(entity.getCajaMaterial()
                    .getBodega()
                    .getSlug())) {
            // No revelamos que existe en otra bodega
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Configuración de empaquetado no encontrada en esta bodega");
        }

        configRepo.delete(entity);
    }

    // ===== Helpers =====

    private ProductoEntity getAndCheckCaja(String slug, Long cajaId) {
        ProductoEntity caja = productoRepo.findById(cajaId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Caja / estuche no encontrado"));

        if (caja.getBodega() == null ||
            !slug.equalsIgnoreCase(caja.getBodega().getSlug())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "La caja / estuche no pertenece a esta bodega");
        }

        // Si quieres, aquí puedes añadir comprobación de tipo MATERIAL /
        // familia CAJA-ESTUCHE, usando los campos de ProductoEntity.

        return caja;
    }
}
