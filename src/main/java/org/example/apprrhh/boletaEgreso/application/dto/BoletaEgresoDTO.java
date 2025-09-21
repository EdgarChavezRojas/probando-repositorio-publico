package org.example.apprrhh.boletaEgreso.application.dto;

import java.math.BigDecimal;

public record BoletaEgresoDTO(Long idBoleta,
                              Long idEgreso,
                              String nroDocumento,
                              BigDecimal monto) {
}
