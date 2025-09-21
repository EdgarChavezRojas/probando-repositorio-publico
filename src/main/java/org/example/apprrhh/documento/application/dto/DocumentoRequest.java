package org.example.apprrhh.documento.application.dto;

import jakarta.validation.constraints.*;
import org.example.apprrhh.documento.domain.TipoDocumento;

public record DocumentoRequest(
        @NotNull(message = "El empleado es obligatorio")
        Long idEmpleado,

        @NotNull(message = "El tipo de documento es obligatorio")
        TipoDocumento tipo,

        @NotBlank(message = "La ruta del documento no puede estar vacía")
        String ruta
) {}