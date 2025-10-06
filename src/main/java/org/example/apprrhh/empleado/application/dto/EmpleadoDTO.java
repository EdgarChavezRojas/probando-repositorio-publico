package org.example.apprrhh.empleado.application.dto;

import org.example.apprrhh.empleado.domain.EstadoEmpleado;

import java.time.LocalDate;

public record EmpleadoDTO(Long idEmpleado,
                          Long idSucursal,
                          Long idDepartamento,
                          Long idPuesto,
                          String nroDoc,
                          String tipoDoc,
                          LocalDate fechaNac,
                          String genero,
                          String numeroTelefono,
                          LocalDate fechaIngreso,
                          EstadoEmpleado estado
                         ) {
}
