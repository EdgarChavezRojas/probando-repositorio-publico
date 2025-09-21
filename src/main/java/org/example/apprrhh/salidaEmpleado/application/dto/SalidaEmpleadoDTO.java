package org.example.apprrhh.salidaEmpleado.application.dto;

import java.time.LocalDate;
import java.time.LocalTime;

public record SalidaEmpleadoDTO(Long idSalida,
                                Long idEmpleado,
                                String nroDoc,
                                Long idTipoSalida,
                                String descTipoSalida,
                                LocalDate fecha,
                                LocalTime horaInicio,
                                LocalTime horaFin,
                                Long autorizadoPorId,
                                String autorizadoPorNombr) {
}
