package org.example.apprrhh.comprobanteContable.adapters.out;

import org.example.apprrhh.comprobanteContable.domain.ComprobanteContable;
import org.example.apprrhh.comprobanteContable.domain.EstadoComprobante;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;

public interface ComprobanteContableJpaRepository extends JpaRepository<ComprobanteContable, Long> {
    Page<ComprobanteContable> findByEstado(EstadoComprobante estado, Pageable pageable);
    Page<ComprobanteContable> findByFechaBetween(LocalDate desde, LocalDate hasta, Pageable pageable);
    Page<ComprobanteContable> findByNomina_IdNomina(Long idNomina, Pageable pageable);
}
