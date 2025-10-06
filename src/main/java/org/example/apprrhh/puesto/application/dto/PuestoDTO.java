package org.example.apprrhh.puesto.application.dto;

public record PuestoDTO(Long idPuesto,
                        String titulo,
                        String nivel,
                        Double salarioBase,
                        String descripcion,
                        Boolean estado) {
}
