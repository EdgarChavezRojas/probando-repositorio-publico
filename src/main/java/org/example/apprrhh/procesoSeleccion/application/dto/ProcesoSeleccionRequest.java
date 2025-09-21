package org.example.apprrhh.procesoSeleccion.application.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ProcesoSeleccionRequest(@NotNull Long idVacante,
                                      @NotNull Long idCandidato,
                                      @NotNull String estado,
                                      Double puntajeTotal,
                                      @Size(max = 500) String observaciones) {
}
