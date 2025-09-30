package org.example.apprrhh.empleado.adapters.out;

import lombok.RequiredArgsConstructor;
import org.example.apprrhh.empleado.application.dto.EmpleadoAuditoriaResponse;
import org.example.apprrhh.empleado.application.mapper.EmpleadoAuditoriaMapper;
import org.example.apprrhh.empleado.domain.EmpleadoAuditoria;
import org.example.apprrhh.empleado.domain.EmpleadoAuditoriaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;


@Component
@RequiredArgsConstructor
public class EmpleadoAuditoriaRepositoryAdapter implements EmpleadoAuditoriaRepository {

    private final EmpleadoAuditoriaJpaRepository jpaRepository;
    private final EmpleadoAuditoriaMapper mapper;

    @Override
    public EmpleadoAuditoria save(EmpleadoAuditoria auditoria) {
        return jpaRepository.save(auditoria);
    }

    @Override
    public List<EmpleadoAuditoriaResponse> obtenerAuditoriaPorEmpleado(Long idEmpleado) {
        return jpaRepository.findByIdEmpleadoOrderByFechaAuditoriaDesc(idEmpleado)
                .stream()
                .map(mapper::toResponse)
                .toList();
    }

    @Override
    public Page<EmpleadoAuditoriaResponse> obtenerAuditoriaPorEmpleadoConPaginacion(Long idEmpleado, Pageable pageable) {
        return jpaRepository.findByIdEmpleadoOrderByFechaAuditoriaDesc(idEmpleado, pageable)
                .map(mapper::toResponse);
    }

    @Override
    public List<EmpleadoAuditoriaResponse> obtenerAuditoriaPorFechas(LocalDateTime desde, LocalDateTime hasta) {
        return jpaRepository.findByFechaAuditoriaBetween(desde, hasta)
                .stream()
                .map(mapper::toResponse)
                .toList();
    }

    @Override
    public List<EmpleadoAuditoriaResponse> obtenerAuditoriaPorEmpleadoYFechas(
            Long idEmpleado, LocalDateTime desde, LocalDateTime hasta) {
        return jpaRepository.findByIdEmpleadoAndFechaAuditoriaBetween(idEmpleado, desde, hasta)
                .stream()
                .map(mapper::toResponse)
                .toList();
    }

    @Override
    public List<EmpleadoAuditoriaResponse> obtenerAuditoriaPorAccion(String accion) {
        return jpaRepository.findByAccionOrderByFechaAuditoriaDesc(accion)
                .stream()
                .map(mapper::toResponse)
                .toList();
    }

    @Override
    public List<EmpleadoAuditoriaResponse> obtenerAuditoriaPorUsuario(String usuario) {
        return jpaRepository.findByUsuarioAuditoriaOrderByFechaAuditoriaDesc(usuario)
                .stream()
                .map(mapper::toResponse)
                .toList();
    }
}
