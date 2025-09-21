package org.example.apprrhh.analisisSentimiento.domain;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface AnalisisSentimientoRepository {
    AnalisisSentimiento save(AnalisisSentimiento entity);
    Optional<AnalisisSentimiento> findById(Long id);
    void deleteById(Long id);
    Page<AnalisisSentimiento> findAll(Pageable pageable);
    Page<AnalisisSentimiento> findByEmpleado(Long idEmpleado, Pageable pageable);
    List<Object[]> estadisticasPorOrigen();
    List<Object[]> tendenciaDiaria();
    Page<AnalisisSentimiento> findByOrigen(OrigenSentimiento origen, Pageable pageable);
    Page<AnalisisSentimiento> findByRangoFechas(
            LocalDateTime desde,
             LocalDateTime hasta,
            Pageable pageable
    );
}
