package org.example.apprrhh.anticipoSueldo.application.dto;

import org.example.apprrhh.anticipoSueldo.domain.EstadoAnticipo;

import java.math.BigDecimal;
import java.time.LocalDate;

public record AnticipoSueldoDTO(Long idAnticipo,
                                Long idEmpleado,
                                String nroDoc,
                                BigDecimal monto,
                                LocalDate fechaSolicitud,
                                EstadoAnticipo estadoAprobacion,
                                LocalDate fechaPago,
                                String observacion) {
}
