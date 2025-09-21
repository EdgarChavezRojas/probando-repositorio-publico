package org.example.apprrhh.pagoPersonal.application.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PagoPersonalDTO(Long idPago,
                              Long idEmpleado,
                              Long idNomina,
                              String metodoPago,
                              BigDecimal monto,
                              LocalDateTime fechaPago,
                              String referencia,
                              String estado) {
}
