package org.example.apprrhh.contrato.application.dto;

import org.example.apprrhh.contrato.domain.EstadoContrato;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ContratoDTO(Long idContrato,
                          Long idEmpleado,
                          Long idTipoContrato,
                          LocalDate fechaInicio,
                          LocalDate fechaFin,
                          BigDecimal salario,
                          EstadoContrato estado,
                          String pdfContrato) {
}
