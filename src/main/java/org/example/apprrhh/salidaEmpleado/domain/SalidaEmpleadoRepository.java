package org.example.apprrhh.salidaEmpleado.domain;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

public interface SalidaEmpleadoRepository {
    SalidaEmpleado save(SalidaEmpleado entity);

    Optional<SalidaEmpleado> findById(Long id);

    void deleteById(Long id);

    Page<SalidaEmpleado> findAll(Pageable pageable);

    Page<SalidaEmpleado> findByEmpleado(Long idEmpleado, Pageable pageable);

    Page<SalidaEmpleado> findByPeriodo(LocalDate desde, LocalDate hasta, Pageable pageable);

    Page<SalidaEmpleado> findByAutorizador(Long idUsuario, Pageable pageable);

    Long contarSalidasPorEmpleado( Long idEmpleado,
                                   LocalDate desde,
                                 LocalDate hasta);
    List<Object[]> consolidadoPorAutorizador( LocalDate desde,
                                              LocalDate hasta);
    Long contarSolapamientos( Long idEmpleado,
                               LocalDate fecha,
                              LocalTime horaInicio,
                              LocalTime horaFin, Long idSalida);
}
