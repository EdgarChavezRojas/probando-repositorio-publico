package org.example.apprrhh.empleado.application;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.apprrhh.empleado.application.dto.EmpleadoAuditoriaResponse;
import org.example.apprrhh.empleado.application.dto.EmpleadoAuditoriaEvent;
import org.example.apprrhh.empleado.domain.Empleado;
import org.example.apprrhh.empleado.domain.EmpleadoAuditoria;
import org.example.apprrhh.empleado.domain.EmpleadoAuditoriaRepository;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.event.EventListener;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.PostConstruct;
import java.time.LocalDateTime;
import java.util.List;


@Slf4j
@Service
@RequiredArgsConstructor
public class EmpleadoAuditoriaService {

    private final EmpleadoAuditoriaRepository jpaRepository;
    private final ApplicationEventPublisher eventPublisher;

    @PostConstruct
    public void init() {
        EmpleadoAuditListener.setEventPublisher(eventPublisher);
    }

    @EventListener
    @Async
    @Transactional
    public void handleEmpleadoAuditoriaEvent(EmpleadoAuditoriaEvent event) {
        try {
            Empleado empleado = event.empleado();

            EmpleadoAuditoria auditoria = EmpleadoAuditoria.builder()
                    .idEmpleado(empleado.getIdEmpleado())
                    .nroDoc(empleado.getNroDoc())
                    .tipoDoc(empleado.getTipoDoc())
                    .estado(empleado.getEstado() != null ? empleado.getEstado().name() : null)
                    .idDepartamento(empleado.getDepartamento() != null ? empleado.getDepartamento().getIdDepartamento() : null)
                    .idPuesto(empleado.getPuesto() != null ? empleado.getPuesto().getIdPuesto() : null)
                    .idSucursal(empleado.getSucursal() != null ? empleado.getSucursal().getIdSucursal() : null)
                    .fechaIngreso(empleado.getFechaIngreso() != null ? empleado.getFechaIngreso().toString() : null)
                    .genero(empleado.getGenero())
                    .build();

            auditoria.setEstadoAnterior(event.estadoAnterior());
            auditoria.setEstadoActual(event.estadoActual());
            auditoria.setAccion(event.accion());

            jpaRepository.save(auditoria);
            log.info("Auditoría {} registrada para empleado ID: {}", event.accion(), empleado.getIdEmpleado());
        } catch (Exception e) {
            log.error("Error al procesar evento de auditoría para empleado ID: {}, Error: {}",
                     event.empleado().getIdEmpleado(), e.getMessage());
        }
    }


    @Transactional(readOnly = true)
    public List<EmpleadoAuditoriaResponse> obtenerAuditoriaPorEmpleado(Long idEmpleado) {
        log.info("Obteniendo historial de auditoría para empleado ID: {}", idEmpleado);
        return jpaRepository.obtenerAuditoriaPorEmpleado(idEmpleado);
    }

    @Transactional(readOnly = true)
    public Page<EmpleadoAuditoriaResponse> obtenerAuditoriaPorEmpleadoConPaginacion(Long idEmpleado, Pageable pageable) {
        log.info("Obteniendo historial paginado de auditoría para empleado ID: {}", idEmpleado);
        return jpaRepository.obtenerAuditoriaPorEmpleadoConPaginacion(idEmpleado, pageable);
    }

    @Transactional(readOnly = true)
    public List<EmpleadoAuditoriaResponse> obtenerAuditoriaPorFechas(LocalDateTime desde, LocalDateTime hasta) {
        log.info("Obteniendo auditoría de empleados desde {} hasta {}", desde, hasta);
        return jpaRepository.obtenerAuditoriaPorFechas(desde, hasta);
    }

    @Transactional(readOnly = true)
    public List<EmpleadoAuditoriaResponse> obtenerAuditoriaPorEmpleadoYFechas(
            Long idEmpleado, LocalDateTime desde, LocalDateTime hasta) {
        log.info("Obteniendo auditoría para empleado ID: {} desde {} hasta {}", idEmpleado, desde, hasta);
        return jpaRepository.obtenerAuditoriaPorEmpleadoYFechas(idEmpleado, desde, hasta);
    }

    @Transactional(readOnly = true)
    public List<EmpleadoAuditoriaResponse> obtenerAuditoriaPorAccion(String accion) {
        log.info("Obteniendo auditoría de empleados por acción: {}", accion);
        return jpaRepository.obtenerAuditoriaPorAccion(accion);
    }

    @Transactional(readOnly = true)
    public List<EmpleadoAuditoriaResponse> obtenerAuditoriaPorUsuario(String usuario) {
        log.info("Obteniendo auditoría de empleados por usuario: {}", usuario);
        return jpaRepository.obtenerAuditoriaPorUsuario(usuario);
    }
}
