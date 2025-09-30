package org.example.apprrhh.documento.application.dto;

import java.time.LocalDateTime;

public record DocumentoAuditoriaResponse(
        Long idAuditoria,
        Long idDocumento,
        Long idEmpleado,
        String tipo,
        String ruta,
        String fechaSubida,
        String accion,
        String campoModificado,
        String estadoAnterior,
        String estadoActual,
        LocalDateTime fechaAuditoria,
        String usuarioAuditoria
) {}
