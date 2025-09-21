package org.example.apprrhh.boletaEgreso.adapters.out;

import lombok.RequiredArgsConstructor;
import org.example.apprrhh.boletaEgreso.domain.BoletaEgreso;
import org.example.apprrhh.boletaEgreso.domain.BoletaEgresoId;
import org.example.apprrhh.boletaEgreso.domain.BoletaEgresoRepository;
import org.example.apprrhh.egresoEmpleado.application.dto.ConsolidadoEgresoDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class BoletaEgresoRepositoryAdapter implements BoletaEgresoRepository {

    private final BoletaEgresoJpaRepository jpa;

    @Override
    public BoletaEgreso save(BoletaEgreso entity) {
        return jpa.save(entity);
    }

    @Override
    public Optional<BoletaEgreso> findById(BoletaEgresoId id) {
        return jpa.findById(id);
    }

    @Override
    public void deleteById(BoletaEgresoId id) {
        jpa.deleteById(id);
    }

    @Override
    public Page<BoletaEgreso> findByBoleta(Long idBoleta, Pageable pageable) {
        return jpa.findByBoletaPago_IdBoletaPago(idBoleta, pageable);
    }

    @Override
    public Page<BoletaEgreso> findByEgreso(Long idEgreso, Pageable pageable) {
        return jpa.findByEgresoEmpleado_IdEgreso(idEgreso, pageable);
    }

    @Override
    public Page<BoletaEgreso> findAll(Pageable pageable) {
        return jpa.findAll(pageable);
    }

    @Override
    public boolean existsById(BoletaEgresoId id) {
        return jpa.existsById(id);
    }

    @Override
    public boolean existsById_IdBoletaAndId_IdEgreso(Long idBoleta, Long idEgreso) {
        return jpa.existsByIdBoletaEgreso_IdBoletaAndIdBoletaEgreso_IdEgreso(idBoleta, idEgreso);
    }

    @Override
    public List<ConsolidadoEgresoDTO> obtenerConsolidadoPorEmpleado(Long idEmpleado) {
        return jpa.obtenerConsolidadoPorEmpleado(idEmpleado);
    }

    @Override
    public List<BoletaEgreso> findById_IdBoleta(Long idBoletaPago) {
        return jpa.findByBoletaPago_IdBoletaPago(idBoletaPago);
    }
}