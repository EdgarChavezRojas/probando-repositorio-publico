package org.example.apprrhh.nomina.domain;

import org.example.apprrhh.nomina.application.dto.NominaAuditoriaResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;


public interface NominaAuditoriaRepository {
    NominaAuditoria save(NominaAuditoria nominaAuditoria);
    List<NominaAuditoriaResponse> obtenerAuditoriaPorNomina(Long idNomina);

    Page<NominaAuditoriaResponse> obtenerAuditoriaPorNominaConPaginacion(Long idNomina, Pageable pageable);

    List<NominaAuditoriaResponse> obtenerAuditoriaPorFechas(LocalDateTime desde, LocalDateTime hasta);

    List<NominaAuditoriaResponse> obtenerAuditoriaPorNominaYFechas(
            Long idNomina, LocalDateTime desde, LocalDateTime hasta);

    List<NominaAuditoriaResponse> obtenerAuditoriaPorAccion(String accion);


    List<NominaAuditoriaResponse> obtenerAuditoriaPorUsuario(String usuario);
}
