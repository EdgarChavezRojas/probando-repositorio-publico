package org.example.apprrhh.notificacion.domain;

import org.springframework.data.domain.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface NotificacionRepository {
    Notificacion save(Notificacion n);
    Optional<Notificacion> findById(Long id);
    Page<Notificacion> findByEmpleado(Long idEmpleado, Pageable pageable);
    Page<Notificacion> findByRangoFechas(LocalDateTime desde, LocalDateTime hasta, Pageable pageable);
    List<Object[]> conteoPorEstado(Long idEmpleado);
}