package org.example.apprrhh.parametroAntiguedad.application.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record ParametroAntiguedadRequest(@NotNull(message = "La fecha de vigencia desde es obligatoria")
                                         LocalDate vigenciaDesde,

                                         @NotNull(message = "La fecha de vigencia hasta es obligatoria")
                                         LocalDate vigenciaHasta,

                                         @NotNull(message = "El campo años desde es obligatorio")
                                         @Min(value = 0, message = "Los años desde deben ser mayores o iguales a 0")
                                         Integer aniosDesde,

                                         @NotNull(message = "El campo años hasta es obligatorio")
                                         @Min(value = 0, message = "Los años hasta deben ser mayores o iguales a 0")
                                         Integer aniosHasta,

                                         @NotNull(message = "El porcentaje es obligatorio")
                                         @DecimalMin(value = "0.0", inclusive = false, message = "El porcentaje debe ser mayor a 0")
                                         @DecimalMax(value = "100.0", message = "El porcentaje no puede ser mayor a 100")
                                         Double porcentaje) {
}
