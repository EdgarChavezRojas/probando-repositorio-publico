package org.example.apprrhh.departamento.application.dto;

public record DepartamentoDTO(Long idDepartamento,
                              String nombre,
                              String descripcion,
                              Long idJefe,
                              Boolean estado) {
}
