package org.example.apprrhh.permisoEspecial.application.dto;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public record PermisoEspecialDTO(Long idPermEsp,
                                 Long idEmpleado,
                                 String tipo,
                                 LocalDate desde,
                                 LocalDate hasta,
                                 LocalTime ventanaInicio,
                                 LocalTime ventanaFin,
                                 List<Integer> diasSemana,
                                 boolean goceHaberes,
                                 Long aprobadoPor) {
}
