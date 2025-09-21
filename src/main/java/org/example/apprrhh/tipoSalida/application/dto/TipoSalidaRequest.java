package org.example.apprrhh.tipoSalida.application.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record TipoSalidaRequest(@NotBlank
                                 @Size(max = 100)
                                 String nombre,

                                @Size(max = 255)
                                 String descripcion,

                                @NotNull
                                 Boolean goceHaberes) {
}
