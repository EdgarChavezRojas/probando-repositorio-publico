package org.example.apprrhh.feriado.application.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record FeriadoRequest(@Size(max = 100) String pais,
                             @NotNull LocalDate fecha,
                             @NotBlank @Size(max = 200) String descripcion,
                             Long sucursalId) {
}
