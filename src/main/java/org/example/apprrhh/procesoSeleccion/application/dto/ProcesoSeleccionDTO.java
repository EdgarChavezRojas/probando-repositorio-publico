package org.example.apprrhh.procesoSeleccion.application.dto;

public record ProcesoSeleccionDTO( Long idProceso,
                                   Long idVacante,
                                   Long idCandidato,
                                   String estado,
                                   Double puntajeTotal,
                                   String observaciones) {
}
