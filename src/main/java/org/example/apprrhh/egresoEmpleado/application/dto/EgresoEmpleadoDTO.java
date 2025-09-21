package org.example.apprrhh.egresoEmpleado.application.dto;

import java.math.BigDecimal;

public record EgresoEmpleadoDTO(Long idEgreso,
                                Long idEmpleado,
                                Long idTipoEgreso,
                                String periodo,
                                BigDecimal monto,
                                String motivo,
                                String estado) {
}
