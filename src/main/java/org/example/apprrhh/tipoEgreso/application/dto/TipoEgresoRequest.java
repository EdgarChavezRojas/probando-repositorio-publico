package org.example.apprrhh.tipoEgreso.application.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record TipoEgresoRequest(@NotBlank
                                 @Size(max = 100)
                                 String nombre,

                                @Size(max = 255)
                                 String descripcion) {
}
