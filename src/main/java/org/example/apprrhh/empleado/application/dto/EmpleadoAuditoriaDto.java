package org.example.apprrhh.empleado.application.dto;

import java.time.LocalDate;

/**
 * DTO simple para auditoría de Empleado sin relaciones complejas
 * Evita referencias cíclicas al serializar a JSON
 */
public record EmpleadoAuditoriaDto(
        Long idEmpleado,
        String nroDoc,
        String tipoDoc,
        LocalDate fechaNac,
        String genero,
        LocalDate fechaIngreso,
        String estado,
        Long idSucursal,
        Long idDepartamento,
        Long idPuesto
) {
    /**
     * Factory method para crear DTO desde entidad Empleado
     */
    public static EmpleadoAuditoriaDto fromEntity(org.example.apprrhh.empleado.domain.Empleado empleado) {
        if (empleado == null) return null;

        return new EmpleadoAuditoriaDto(
                empleado.getIdEmpleado(),
                empleado.getNroDoc(),
                empleado.getTipoDoc(),
                empleado.getFechaNac(),
                empleado.getGenero(),
                empleado.getFechaIngreso(),
                empleado.getEstado() != null ? empleado.getEstado().name() : null,
                empleado.getSucursal() != null ? empleado.getSucursal().getIdSucursal() : null,
                empleado.getDepartamento() != null ? empleado.getDepartamento().getIdDepartamento() : null,
                empleado.getPuesto() != null ? empleado.getPuesto().getIdPuesto() : null
        );
    }
}
