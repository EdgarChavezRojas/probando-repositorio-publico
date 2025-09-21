package org.example.apprrhh.boletaIngreso.adapters.out;

import lombok.RequiredArgsConstructor;
import org.example.apprrhh.boletaIngreso.domain.BoletaIngreso;
import org.example.apprrhh.boletaIngreso.domain.BoletaIngresoId;
import org.example.apprrhh.boletaIngreso.domain.BoletaIngresoRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@RequiredArgsConstructor
@Component
public class BoletaIngresoRepositoryAdapter implements BoletaIngresoRepository {

    private final BoletaIngresoJpaRepository jpaRepository;

    @Override
    public BoletaIngreso save(BoletaIngreso entity) {
        return jpaRepository.save(entity);
    }

    @Override
    public Optional<BoletaIngreso> findById(BoletaIngresoId id) {
        return jpaRepository.findById(id);
    }

    @Override
    public void deleteById(BoletaIngresoId id) {
        jpaRepository.deleteById(id);
    }

    @Override
    public Page<BoletaIngreso> findAll(Pageable pageable) {
        return jpaRepository.findAll(pageable);
    }

    @Override
    public Page<BoletaIngreso> findByBoleta(Long idBoleta, Pageable pageable) {
        return jpaRepository.findByBoletaPago_IdBoletaPago(idBoleta, pageable);
    }

    @Override
    public Page<BoletaIngreso> findByIngreso(Long idIngreso, Pageable pageable) {
        return jpaRepository.findByIngresoEmpleado_IdIngreso(idIngreso, pageable);
    }

    @Override
    public boolean existsById(BoletaIngresoId id) {
        return jpaRepository.existsById(id);
    }

    @Override
    public List<BoletaIngreso> findAll() {
        return jpaRepository.findAll();
    }

    @Override
    public BigDecimal obtenerConsolidadoPorBoleta(Long idBoleta) {
        return jpaRepository.obtenerConsolidadoPorBoleta(idBoleta);
    }

    @Override
    public BigDecimal obtenerConsolidadoPorIngreso(Long idIngreso) {
        return jpaRepository.obtenerConsolidadoPorIngreso(idIngreso);
    }

    @Override
    public Page<BoletaIngreso> findByMontoBetween(BigDecimal min, BigDecimal max, Pageable pageable) {
        return jpaRepository.findByMontoBetween(min, max, pageable);
    }

    @Override
    public Page<BoletaIngreso> findByPeriodo(LocalDate desde, LocalDate hasta, Pageable pageable) {
        return jpaRepository.findByPeriodo(desde, hasta, pageable);
    }

    @Override
    public Page<BoletaIngreso> findBySucursal(Long idSucursal, Pageable pageable) {
        return jpaRepository.findBySucursal(idSucursal, pageable);
    }
}