package org.example.apprrhh.documento.application.dto;

import org.example.apprrhh.documento.domain.TipoDocumento;

import java.time.LocalDateTime;

public record DocumentoDTO(Long idDocumento,
                           Long idEmpleado,
                           TipoDocumento tipo,
                           String ruta,
                           LocalDateTime fechaSubida) {
}
