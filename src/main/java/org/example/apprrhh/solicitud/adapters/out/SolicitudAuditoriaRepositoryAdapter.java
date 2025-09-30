package org.example.apprrhh.solicitud.adapters.out;

import lombok.RequiredArgsConstructor;
import org.example.apprrhh.solicitud.application.dto.SolicitudAuditoriaResponse;
import org.example.apprrhh.solicitud.application.mapper.SolicitudAuditoriaMapper;
import org.example.apprrhh.solicitud.domain.SolicitudAuditoriaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;


@Component
@RequiredArgsConstructor
public class SolicitudAuditoriaRepositoryAdapter implements SolicitudAuditoriaRepository {

    private final SolicitudAuditoriaJpaRepository jpaRepository;
    private final SolicitudAuditoriaMapper mapper;

    @Override
    public List<SolicitudAuditoriaResponse> obtenerAuditoriaPorSolicitud(Long idSolicitud) {
        return jpaRepository.findByIdSolicitudOrderByFechaAuditoriaDesc(idSolicitud)
                .stream()
                .map(mapper::toResponse)
                .toList();
    }

    @Override
    public Page<SolicitudAuditoriaResponse> obtenerAuditoriaPorSolicitudConPaginacion(Long idSolicitud, Pageable pageable) {
        return jpaRepository.findByIdSolicitudOrderByFechaAuditoriaDesc(idSolicitud, pageable)
                .map(mapper::toResponse);
    }

    @Override
    public List<SolicitudAuditoriaResponse> obtenerAuditoriaPorFechas(LocalDateTime desde, LocalDateTime hasta) {
        return jpaRepository.findByFechaAuditoriaBetween(desde, hasta)
                .stream()
                .map(mapper::toResponse)
                .toList();
    }

    @Override
    public List<SolicitudAuditoriaResponse> obtenerAuditoriaPorSolicitudYFechas(
            Long idSolicitud, LocalDateTime desde, LocalDateTime hasta) {
        return jpaRepository.findByIdSolicitudAndFechaAuditoriaBetween(idSolicitud, desde, hasta)
                .stream()
                .map(mapper::toResponse)
                .toList();
    }

    @Override
    public List<SolicitudAuditoriaResponse> obtenerAuditoriaPorAccion(String accion) {
        return jpaRepository.findByAccionOrderByFechaAuditoriaDesc(accion)
                .stream()
                .map(mapper::toResponse)
                .toList();
    }

    @Override
    public List<SolicitudAuditoriaResponse> obtenerAuditoriaPorUsuario(String usuario) {
        return jpaRepository.findByUsuarioAuditoriaOrderByFechaAuditoriaDesc(usuario)
                .stream()
                .map(mapper::toResponse)
                .toList();
    }
}
