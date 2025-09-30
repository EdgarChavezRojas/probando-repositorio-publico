package org.example.apprrhh.solicitud.domain;

import org.example.apprrhh.solicitud.application.dto.SolicitudAuditoriaResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;


public interface SolicitudAuditoriaRepository {


    List<SolicitudAuditoriaResponse> obtenerAuditoriaPorSolicitud(Long idSolicitud);

    Page<SolicitudAuditoriaResponse> obtenerAuditoriaPorSolicitudConPaginacion(Long idSolicitud, Pageable pageable);

    List<SolicitudAuditoriaResponse> obtenerAuditoriaPorFechas(LocalDateTime desde, LocalDateTime hasta);


    List<SolicitudAuditoriaResponse> obtenerAuditoriaPorSolicitudYFechas(
            Long idSolicitud, LocalDateTime desde, LocalDateTime hasta);

    List<SolicitudAuditoriaResponse> obtenerAuditoriaPorAccion(String accion);


    List<SolicitudAuditoriaResponse> obtenerAuditoriaPorUsuario(String usuario);
}
