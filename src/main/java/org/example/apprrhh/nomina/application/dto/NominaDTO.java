package org.example.apprrhh.nomina.application.dto;

import java.time.LocalDate;

public record NominaDTO(Long idNomina,
                        Long idGrupo,
                        Long idTipoPago,
                        String periodo,
                        LocalDate fechaProceso,
                        String estado,
                        Long idFlujoAprobacion,
                        Long idPlantillaPlanilla) {
}
