package org.example.apprrhh.boletaPago.application.dto;

public record BoletaPagoDTO(Long idBoletaPago,
                            Long idNomina,
                            Long idEmpleado,
                            Double salarioBase,
                            Double horasExtras,
                            Double bonos,
                            Double deducciones,
                            Double neto,
                            Long idPlantillaBoleta) {
}
