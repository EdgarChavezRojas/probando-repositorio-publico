package org.example.apprrhh.prediccionRotacion.domain;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface PrediccionRotacionRepository {
    PrediccionRotacion save(PrediccionRotacion entity);

    Optional<PrediccionRotacion> findById(Long id);

    void deleteById(Long id);

    Page<PrediccionRotacion> findAll(Pageable pageable);


    Page<PrediccionRotacion> findByEmpleado(Long idEmpleado, Pageable pageable);


    Page<PrediccionRotacion> findEmpleadosEnRiesgo(Double umbral, Pageable pageable);
    List<Object[]> consolidadoRiesgoPorEmpleado();
    Double promedioProbabilidadPorModelo( Long idModelo);
    List<Object[]> obtenerDistribucionPorModelo();

    Page<PrediccionRotacion> findByModeloIA_IdModelo(Long idModelo, Pageable pageable);
    Page<PrediccionRotacion> findByFechaPredBetween( Long idEmpleado,LocalDateTime desde,
                                                     LocalDateTime hasta,
                                                    Pageable pageable);
    boolean existsById(Long id);
}
