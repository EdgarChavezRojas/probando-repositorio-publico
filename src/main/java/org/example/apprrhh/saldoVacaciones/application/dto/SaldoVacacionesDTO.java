package org.example.apprrhh.saldoVacaciones.application.dto;

public record SaldoVacacionesDTO(Long idSaldoVacaciones,
                                 Long idEmpleado,
                                 Long idPolitica,
                                 Integer anio,
                                 Integer diasAsignados,
                                 Integer diasTomados,
                                 Integer diasSaldo) {
}
