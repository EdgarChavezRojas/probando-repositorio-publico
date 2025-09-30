package org.example.apprrhh.empleado.application.dto;

import org.example.apprrhh.empleado.domain.Empleado;

/**
 * Evento de auditoría para empleados
 * Se publica cuando ocurre un cambio en la entidad Empleado
 *
 * @param accion CREATE, UPDATE, DELETE
 */
public record EmpleadoAuditoriaEvent(Empleado empleado, String accion, String estadoAnterior, String estadoActual) {
}
