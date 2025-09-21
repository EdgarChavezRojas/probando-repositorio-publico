package org.example.apprrhh.empleadoGrupo.application.dto;

import java.time.LocalDate;

public record EmpleadoGrupoDTO(Long idEmpleado, Long idGrupo, LocalDate vigenteDesde, LocalDate vigenteHasta) {}

