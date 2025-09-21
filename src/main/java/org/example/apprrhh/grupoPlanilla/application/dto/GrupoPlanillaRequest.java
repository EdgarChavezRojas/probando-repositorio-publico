package org.example.apprrhh.grupoPlanilla.application.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import org.example.apprrhh.grupoPlanilla.domain.TipoCiclo;

import java.util.List;

public record GrupoPlanillaRequest(
        @NotNull Long idSucursal,
        @NotBlank String nombre,
        String descripcion,
        @NotNull TipoCiclo tipoCiclo,
        String reglasJson,
        @NotBlank @Pattern(regexp = "^[A-Z]{3}$", message = "Moneda debe ser código ISO-4217 de 3 letras")
        String moneda,
        List<Long> empleadoGrupos
) {
}
