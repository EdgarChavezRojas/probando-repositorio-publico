package org.example.apprrhh.nomina.application.dto;

import java.time.LocalDateTime;

public record NominaAuditoriaResponse(
        Long idAuditoria,
        Long idNomina,
        String periodo,
        String fechaProceso,
        String estado,
        Long idGrupoPlanilla,
        Long idTipoPago,
        Long idPlantillaPlanilla,
        Long idFlujoAprobacion,
        String accion,
        String campoModificado,
        String estadoAnterior,
        String estadoActual,
        LocalDateTime fechaAuditoria,
        String usuarioAuditoria
) {}
