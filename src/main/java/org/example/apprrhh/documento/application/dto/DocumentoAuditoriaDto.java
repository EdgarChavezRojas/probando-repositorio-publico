package org.example.apprrhh.documento.application.dto;

import java.time.LocalDateTime;


public record DocumentoAuditoriaDto(
        Long idDocumento,
        Long idEmpleado,
        String tipo,
        String ruta,
        LocalDateTime fechaSubida
) {

    public static DocumentoAuditoriaDto fromEntity(org.example.apprrhh.documento.domain.Documento documento) {
        if (documento == null) return null;

        return new DocumentoAuditoriaDto(
                documento.getIdDocumento(),
                documento.getEmpleado() != null ? documento.getEmpleado().getIdEmpleado() : null,
                documento.getTipo() != null ? documento.getTipo().name() : null,
                documento.getRuta(),
                documento.getFechaSubida()
        );
    }
}
