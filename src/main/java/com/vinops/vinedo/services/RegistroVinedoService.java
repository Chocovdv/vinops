package com.vinops.vinedo.services;

import java.math.BigDecimal;
import java.time.LocalDate;

import java.util.List;
import java.util.NoSuchElementException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.vinops.bodega.entities.BodegaEntity;
import com.vinops.bodega.services.BodegaService;
import com.vinops.vinedo.dto.VendimiaEstimacionDto;
import com.vinops.vinedo.entities.ParcelaEntity;
import com.vinops.vinedo.entities.RegistroVinedoEntity;
import com.vinops.vinedo.entities.TipoRegistroVinedo;
import com.vinops.vinedo.repositories.ParcelaRepository;
import com.vinops.vinedo.repositories.RegistroVinedoRepository;


import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RegistroVinedoService {

        private final RegistroVinedoRepository registroRepo;
        private final ParcelaRepository parcelaRepository;
        private final BodegaService bodegaService;
        private final VendimiaMlService vendimiaMlService;

        // ========= ÚLTIMO MUESTREO =========

        public RegistroVinedoEntity obtenerUltimoMuestreo(
                        String slugBodega,
                        Long parcelaId) {
                BodegaEntity bodega = bodegaService.obtenerPorSlug(slugBodega);

                // asegurar parcela en esa bodega
                parcelaRepository.findByIdAndBodega_Id(parcelaId, bodega.getId())
                                .orElseThrow(() -> new NoSuchElementException(
                                                "Parcela no encontrada para id " + parcelaId +
                                                                " en la bodega con slug " + slugBodega));

                return registroRepo
                                .findTopByBodega_IdAndParcela_IdAndTipoOrderByFechaDesc(
                                                bodega.getId(),
                                                parcelaId,
                                                TipoRegistroVinedo.MUESTREO)
                                .orElseThrow(() -> new NoSuchElementException(
                                                "No hay muestreos para la parcela " + parcelaId +
                                                                " en la bodega " + slugBodega));
        }

        // ========= ESTIMACIÓN VENDIMIA (IA) =========

       public VendimiaEstimacionDto estimarVendimiaParaParcela(
        String slugBodega,
        Long parcelaId
) {
    RegistroVinedoEntity muestreo = obtenerUltimoMuestreo(slugBodega, parcelaId);

    BigDecimal valorParam = muestreo.getValorParametro();
    if (valorParam == null) {
        throw new IllegalArgumentException(
                "El último muestreo no tiene valor de parámetro, no se puede estimar la vendimia."
        );
    }

    double valor = valorParam.doubleValue();
    Double grado = (muestreo.getGradoProbable() != null)
            ? muestreo.getGradoProbable().doubleValue()
            : null;
    LocalDate fechaMuestreo = muestreo.getFecha();

    double diasRestantes = vendimiaMlService.estimarDiasHastaVendimia(
            valor, grado, fechaMuestreo
    );
    LocalDate fechaEstimada = vendimiaMlService.estimarFechaVendimia(
            valor, grado, fechaMuestreo
    );

    return new VendimiaEstimacionDto(
            parcelaId,
            muestreo.getId(),
            muestreo.getParametro(),
            muestreo.getValorParametro(),
            muestreo.getGradoProbable(),
            fechaMuestreo,
            diasRestantes,
            fechaEstimada
    );
}


        // ========= LECTURAS =========

        public List<RegistroVinedoEntity> listarPorSlugYParcela(String slugBodega, Long parcelaId) {
                BodegaEntity bodega = bodegaService.obtenerPorSlug(slugBodega);

                // Verificamos que la parcela existe en esa bodega
                ParcelaEntity parcela = parcelaRepository.findByIdAndBodega_Id(parcelaId, bodega.getId())
                                .orElseThrow(() -> new NoSuchElementException(
                                                "Parcela no encontrada para id " + parcelaId +
                                                                " en la bodega con slug " + slugBodega));

                return registroRepo.findByBodega_IdAndParcela_Id(bodega.getId(), parcela.getId());
        }

        /**
         * Lista registros de una parcela aplicando filtros opcionales:
         * - tipo: LABOR / TRATAMIENTO / MUESTREO / VENDIMIA
         * - desde / hasta: rango de fechas (ambos inclusive)
         */
        public List<RegistroVinedoEntity> listarFiltrado(
                        String slugBodega,
                        Long parcelaId,
                        TipoRegistroVinedo tipo,
                        LocalDate desde,
                        LocalDate hasta) {
                List<RegistroVinedoEntity> base = listarPorSlugYParcela(slugBodega, parcelaId);

                return base.stream()
                                .filter(r -> tipo == null || r.getTipo() == tipo)
                                .filter(r -> desde == null || !r.getFecha().isBefore(desde))
                                .filter(r -> hasta == null || !r.getFecha().isAfter(hasta))
                                .toList();
        }

        public RegistroVinedoEntity obtenerPorIdYSlugYParcela(String slugBodega, Long parcelaId, Long registroId) {
                BodegaEntity bodega = bodegaService.obtenerPorSlug(slugBodega);

                // Aseguramos parcela
                parcelaRepository.findByIdAndBodega_Id(parcelaId, bodega.getId())
                                .orElseThrow(() -> new NoSuchElementException(
                                                "Parcela no encontrada para id " + parcelaId +
                                                                " en la bodega con slug " + slugBodega));

                return registroRepo.findByIdAndBodega_IdAndParcela_Id(registroId, bodega.getId(), parcelaId)
                                .orElseThrow(() -> new NoSuchElementException(
                                                "Registro de viñedo no encontrado para id " + registroId +
                                                                " en la parcela " + parcelaId +
                                                                " de la bodega con slug " + slugBodega));
        }

        // ========= ESCRITURAS =========

        @Transactional
        public RegistroVinedoEntity crearParaParcela(String slugBodega, Long parcelaId, RegistroVinedoEntity datos) {
                BodegaEntity bodega = bodegaService.obtenerPorSlug(slugBodega);

                ParcelaEntity parcela = parcelaRepository.findByIdAndBodega_Id(parcelaId, bodega.getId())
                                .orElseThrow(() -> new NoSuchElementException(
                                                "Parcela no encontrada para id " + parcelaId +
                                                                " en la bodega con slug " + slugBodega));

                datos.setId(null);
                datos.setBodega(bodega);
                datos.setParcela(parcela);

                return guardarValidando(datos);
        }

        /**
         * Guarda un registro (nuevo o existente) aplicando reglas de negocio básicas.
         */
        @Transactional
        public RegistroVinedoEntity guardarValidando(RegistroVinedoEntity r) {

                if (r.getBodega() == null || r.getBodega().getId() == null) {
                        throw new IllegalArgumentException("El registro debe tener una bodega asignada");
                }
                if (r.getParcela() == null || r.getParcela().getId() == null) {
                        throw new IllegalArgumentException("El registro debe tener una parcela asignada");
                }
                // Coherencia bodega-parcela
                if (!r.getBodega().getId().equals(r.getParcela().getBodega().getId())) {
                        throw new IllegalArgumentException("La parcela no pertenece a la bodega del registro");
                }
                if (r.getTipo() == null) {
                        throw new IllegalArgumentException("El tipo de registro es obligatorio");
                }
                if (r.getFecha() == null) {
                        throw new IllegalArgumentException("La fecha del registro es obligatoria");
                }

                validarCamposPorTipo(r);

                // 1) Guardamos
                RegistroVinedoEntity saved = registroRepo.save(r);

                // 2) Lo recargamos usando el EntityGraph para traer la parcela inicializada
                return registroRepo.findByIdAndBodega_IdAndParcela_Id(
                                saved.getId(),
                                r.getBodega().getId(),
                                r.getParcela().getId())
                                .orElse(saved); // por si acaso, devolvemos saved si no lo encuentra (no debería pasar)
        }

        @Transactional
        public void eliminarParaParcela(String slugBodega, Long parcelaId, Long registroId) {
                RegistroVinedoEntity existente = obtenerPorIdYSlugYParcela(slugBodega, parcelaId, registroId);
                registroRepo.delete(existente);
        }

        // ========= VALIDACIÓN SEGÚN TIPO =========

        private void validarCamposPorTipo(RegistroVinedoEntity r) {

                TipoRegistroVinedo tipo = r.getTipo();

                switch (tipo) {
                        case TRATAMIENTO -> validarTratamiento(r);
                        case MUESTREO -> validarMuestreo(r);
                        case VENDIMIA -> validarVendimia(r);
                        case LABOR -> {
                                // LABOR no requiere campos extra obligatorios
                        }
                }
        }

        private void validarTratamiento(RegistroVinedoEntity r) {
                String producto = r.getProductoFitosanitario();
                if (producto == null || producto.isBlank()) {
                        throw new IllegalArgumentException(
                                        "En un TRATAMIENTO es obligatorio indicar el producto fitosanitario");
                }
                Integer plazo = r.getPlazoSeguridadDias();
                if (plazo != null && plazo < 0) {
                        throw new IllegalArgumentException("El plazo de seguridad no puede ser negativo");
                }
        }

        private void validarMuestreo(RegistroVinedoEntity r) {
                String parametro = r.getParametro();
                var valor = r.getValorParametro();

                if (parametro == null || parametro.isBlank()) {
                        throw new IllegalArgumentException(
                                        "En un MUESTREO es obligatorio indicar el parámetro (ej. Brix, pH, Acidez...)");
                }
                if (valor == null || valor.compareTo(BigDecimal.ZERO) < 0) {
                        throw new IllegalArgumentException(
                                        "En un MUESTREO el valor del parámetro debe ser mayor o igual que cero");
                }
        }

        private void validarVendimia(RegistroVinedoEntity r) {
                BigDecimal kilos = r.getKilosUva();
                if (kilos == null || kilos.compareTo(BigDecimal.ZERO) <= 0) {
                        throw new IllegalArgumentException(
                                        "En una VENDIMIA los kilos de uva deben ser mayores que cero");
                }

                BigDecimal grado = r.getGradoProbable();
                if (grado == null || grado.compareTo(BigDecimal.ZERO) <= 0) {
                        throw new IllegalArgumentException(
                                        "En una VENDIMIA el grado probable debe ser mayor que cero");
                }
        }
}
