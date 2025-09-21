package org.example.apprrhh.boletaPago.application.dto;

import jakarta.validation.constraints.NotNull;

public record BoletaPagoRequest(@NotNull Long idNomina,
                                @NotNull Long idEmpleado,
                                @NotNull Double salarioBase,
                                Double horasExtras,
                                Double bonos,
                                Double deducciones,
                                Long idPlantillaBoleta) {
}
