package org.example.apprrhh.boletaIngreso.application.dto;

import java.math.BigDecimal;

public record BoletaIngresoDTO(Long idBoleta,
                               Long idIngreso,
                               BigDecimal monto) {
}
