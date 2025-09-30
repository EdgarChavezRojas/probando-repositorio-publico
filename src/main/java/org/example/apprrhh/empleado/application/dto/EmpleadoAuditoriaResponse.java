package org.example.apprrhh.empleado.application.dto;

import java.time.LocalDateTime;


public record EmpleadoAuditoriaResponse(
        Long idAuditoria,
        Long idEmpleado,
        String nroDoc,
        String tipoDoc,
        String estado,
        Long idDepartamento,
        Long idPuesto,
        Long idSucursal,
        String fechaIngreso,
        String genero,
        String accion,
        String campoModificado,
        String estadoAnterior,
        String estadoActual,
        LocalDateTime fechaAuditoria,
        String usuarioAuditoria
) {}
