package org.example.apprrhh.comprobanteContable.domain;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.Optional;

public interface ComprobanteContableRepository {
    ComprobanteContable save(ComprobanteContable entity);
    Optional<ComprobanteContable> findById(Long id);
    void deleteById(Long id);
    Page<ComprobanteContable> findAll(Pageable pageable);
    Page<ComprobanteContable> findByEstado(EstadoComprobante estado, Pageable pageable);
    Page<ComprobanteContable> findByFechaBetween(LocalDate desde, LocalDate hasta, Pageable pageable);
    Page<ComprobanteContable> findByNomina_IdNomina(Long idNomina, Pageable pageable);
}
