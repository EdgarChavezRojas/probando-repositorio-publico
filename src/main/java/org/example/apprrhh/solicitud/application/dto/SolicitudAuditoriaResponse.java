package org.example.apprrhh.solicitud.application.dto;

import java.time.LocalDateTime;


public record SolicitudAuditoriaResponse(
        Long idAuditoria,
        Long idSolicitud,
        Long idEmpleado,
        String tipo,
        String fechaSolicitud,
        String desde,
        String hasta,
        String estado,
        String motivo,
        String accion,
        String campoModificado,
        String estadoAnterior,
        String estadoActual,
        LocalDateTime fechaAuditoria,
        String usuarioAuditoria
) {}
