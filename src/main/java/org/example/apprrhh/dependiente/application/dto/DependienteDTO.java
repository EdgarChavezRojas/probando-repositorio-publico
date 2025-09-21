package org.example.apprrhh.dependiente.application.dto;

import java.time.LocalDate;

public record DependienteDTO(Long idDependiente,
                             Long idEmpleado,
                             Long idTipoDep,
                             String nombre,
                             LocalDate fechaNacimiento,
                             String nroDoc,
                             Boolean esBeneficiario) {
}
