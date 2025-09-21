package org.example.apprrhh.boletaIngreso.domain;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface BoletaIngresoRepository {
    BoletaIngreso save(BoletaIngreso entity);

    Optional<BoletaIngreso> findById(BoletaIngresoId id);

    void deleteById(BoletaIngresoId id);

    Page<BoletaIngreso> findAll(Pageable pageable);

    Page<BoletaIngreso> findByBoleta(Long idBoleta, Pageable pageable);

    Page<BoletaIngreso> findByIngreso(Long idIngreso, Pageable pageable);

    boolean existsById(BoletaIngresoId id);
    List<BoletaIngreso> findAll();

    BigDecimal obtenerConsolidadoPorBoleta(Long idBoleta);
    BigDecimal obtenerConsolidadoPorIngreso(Long idIngreso);
    Page<BoletaIngreso> findByMontoBetween(BigDecimal min, BigDecimal max, Pageable pageable);
    Page<BoletaIngreso> findByPeriodo(LocalDate desde, LocalDate hasta, Pageable pageable);
    Page<BoletaIngreso> findBySucursal(Long idSucursal, Pageable pageable);
}
