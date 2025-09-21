package org.example.apprrhh.boletaEgreso.domain;

import org.example.apprrhh.egresoEmpleado.application.dto.ConsolidadoEgresoDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface BoletaEgresoRepository {
    BoletaEgreso save(BoletaEgreso entity);
    Optional<BoletaEgreso> findById(BoletaEgresoId id);
    void deleteById(BoletaEgresoId id);
    Page<BoletaEgreso> findByBoleta(Long idBoleta, Pageable pageable);
    Page<BoletaEgreso> findByEgreso(Long idEgreso, Pageable pageable);
    Page<BoletaEgreso> findAll(Pageable pageable);
    boolean existsById(BoletaEgresoId id);
    boolean existsById_IdBoletaAndId_IdEgreso(Long idBoleta, Long idEgreso);
    List<ConsolidadoEgresoDTO> obtenerConsolidadoPorEmpleado(Long idEmpleado);
    List<BoletaEgreso> findById_IdBoleta(Long idBoletaPago);
}
