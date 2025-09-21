package org.example.apprrhh.ingresoEmpleado.application.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record IngresoEmpleadoDTO(Long idIngreso,
                                 Long idEmpleado,
                                 Long idTipoIng,
                                 LocalDate fecha,
                                 Integer cantidadHoras,
                                 BigDecimal monto,
                                 String periodo,
                                 String estado,
                                 Long aprobadoPor) {
}
