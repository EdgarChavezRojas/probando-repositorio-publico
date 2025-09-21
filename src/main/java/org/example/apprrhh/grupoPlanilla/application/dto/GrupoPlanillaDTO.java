package org.example.apprrhh.grupoPlanilla.application.dto;

import org.example.apprrhh.grupoPlanilla.domain.TipoCiclo;
import org.example.apprrhh.empleadoGrupo.application.dto.EmpleadoGrupoDTO;

import java.util.List;

public record GrupoPlanillaDTO(Long idGrupo,
                               Long idSucursal,
                               String nombre,
                               String descripcion,
                               TipoCiclo tipoCiclo,
                               String reglasJson,
                               String moneda,
                               List<EmpleadoGrupoDTO> empleadoGrupos) {
}
