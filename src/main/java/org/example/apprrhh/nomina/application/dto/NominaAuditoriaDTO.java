package org.example.apprrhh.nomina.application.dto;

import org.example.apprrhh.nomina.domain.Nomina;

import java.time.LocalDate;

public record NominaAuditoriaDTO(
        Long idNomina,
        String periodo,
        LocalDate fechaProceso,
        String estado,
        Long idGrupoPlanilla,
        Long idTipoPago,
        Long idPlantillaPlanilla,
        Long idFlujoAprobacion
) {
    public static NominaAuditoriaDTO fromEntity(Nomina nomina) {
        if (nomina == null) return null;

        return new NominaAuditoriaDTO(
                nomina.getIdNomina(),
                nomina.getPeriodo(),
                nomina.getFechaProceso(),
                nomina.getEstado() != null ? nomina.getEstado().name() : null,
                nomina.getGrupoPlanilla() != null ? nomina.getGrupoPlanilla().getIdGrupoPlanilla() : null,
                nomina.getTipoPago() != null ? nomina.getTipoPago().getIdTipoPago() : null,
                nomina.getPlantillaPlanilla() != null ? nomina.getPlantillaPlanilla().getIdPlantillaPlanilla() : null,
                nomina.getFlujoAprobacion() != null ? nomina.getFlujoAprobacion().getIdFlujoAprobacion() : null
        );
    }
}
