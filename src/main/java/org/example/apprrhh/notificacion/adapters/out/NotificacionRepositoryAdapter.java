package org.example.apprrhh.notificacion.adapters.out;

import lombok.RequiredArgsConstructor;
import org.example.apprrhh.notificacion.domain.Notificacion;
import org.example.apprrhh.notificacion.domain.NotificacionRepository;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class NotificacionRepositoryAdapter implements NotificacionRepository {

    private final NotificacionJpaRepository jpa;

    @Override public Notificacion save(Notificacion n) { return jpa.save(n); }
    @Override public Optional<Notificacion> findById(Long id) { return jpa.findById(id); }
    @Override public Page<Notificacion> findByEmpleado(Long idEmpleado, Pageable pageable) {
        return jpa.findByEmpleado_IdEmpleado(idEmpleado, pageable);
    }
    @Override public Page<Notificacion> findByRangoFechas(LocalDateTime d, LocalDateTime h, Pageable p) {
        return jpa.findByRangoFechas(d,h,p);
    }
    @Override public List<Object[]> conteoPorEstado(Long idEmpleado) { return jpa.conteoPorEstado(idEmpleado); }
}