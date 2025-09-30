package org.example.apprrhh.empleado.domain;

import org.example.apprrhh.empleado.application.dto.EmpleadoAuditoriaResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;

public interface EmpleadoAuditoriaRepository {
    EmpleadoAuditoria save(EmpleadoAuditoria auditoria);
     List<EmpleadoAuditoriaResponse> obtenerAuditoriaPorEmpleado(Long idEmpleado);
    Page<EmpleadoAuditoriaResponse> obtenerAuditoriaPorEmpleadoConPaginacion(Long idEmpleado, Pageable pageable);
     List<EmpleadoAuditoriaResponse> obtenerAuditoriaPorFechas(LocalDateTime desde, LocalDateTime hasta);
    List<EmpleadoAuditoriaResponse> obtenerAuditoriaPorEmpleadoYFechas(
            Long idEmpleado, LocalDateTime desde, LocalDateTime hasta);
    List<EmpleadoAuditoriaResponse> obtenerAuditoriaPorAccion(String accion);
    List<EmpleadoAuditoriaResponse> obtenerAuditoriaPorUsuario(String usuario);

}
