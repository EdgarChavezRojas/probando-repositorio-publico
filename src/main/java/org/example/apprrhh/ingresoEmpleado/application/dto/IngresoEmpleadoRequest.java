package org.example.apprrhh.ingresoEmpleado.application.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;

public record IngresoEmpleadoRequest(@NotNull @Positive Long idEmpleado,
                                     @NotNull @Positive Long idTipoIng,
                                     @NotNull @PastOrPresent LocalDate fecha,
                                     @PositiveOrZero Integer cantidadHoras,
                                     @NotNull @DecimalMin(value = "0.00") BigDecimal monto,
                                     @NotBlank @Pattern(regexp = "^(19|20)\\d{2}-(0[1-9]|1[0-2])$", message = "periodo debe ser YYYY-MM")
                                     String periodo) {
}
