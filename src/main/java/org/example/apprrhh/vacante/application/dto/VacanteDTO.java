package org.example.apprrhh.vacante.application.dto;

public record VacanteDTO( Long idVacante,
                          Long idDepartamento,
                          Long idPuesto,
                          String titulo,
                          String descripcion,
                          String estado) {
}
