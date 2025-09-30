package org.example.apprrhh.nomina.adapters.out;

import lombok.RequiredArgsConstructor;
import org.example.apprrhh.nomina.application.dto.NominaAuditoriaResponse;
import org.example.apprrhh.nomina.application.mapper.NominaAuditoriaMapper;
import org.example.apprrhh.nomina.domain.NominaAuditoria;
import org.example.apprrhh.nomina.domain.NominaAuditoriaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;


@Component
@RequiredArgsConstructor
public class NominaAuditoriaRepositoryAdapter implements NominaAuditoriaRepository {

    private final NominaAuditoriaJpaRepository jpaRepository;
    private final NominaAuditoriaMapper mapper;

    @Override
    public NominaAuditoria save(NominaAuditoria nominaAuditoria) {
        return jpaRepository.save(nominaAuditoria);
    }

    @Override
    public List<NominaAuditoriaResponse> obtenerAuditoriaPorNomina(Long idNomina) {
        return jpaRepository.findByIdNominaOrderByFechaAuditoriaDesc(idNomina)
                .stream()
                .map(mapper::toResponse)
                .toList();
    }

    @Override
    public Page<NominaAuditoriaResponse> obtenerAuditoriaPorNominaConPaginacion(Long idNomina, Pageable pageable) {
        return jpaRepository.findByIdNominaOrderByFechaAuditoriaDesc(idNomina, pageable)
                .map(mapper::toResponse);
    }

    @Override
    public List<NominaAuditoriaResponse> obtenerAuditoriaPorFechas(LocalDateTime desde, LocalDateTime hasta) {
        return jpaRepository.findByFechaAuditoriaBetween(desde, hasta)
                .stream()
                .map(mapper::toResponse)
                .toList();
    }

    @Override
    public List<NominaAuditoriaResponse> obtenerAuditoriaPorNominaYFechas(
            Long idNomina, LocalDateTime desde, LocalDateTime hasta) {
        return jpaRepository.findByIdNominaAndFechaAuditoriaBetween(idNomina, desde, hasta)
                .stream()
                .map(mapper::toResponse)
                .toList();
    }

    @Override
    public List<NominaAuditoriaResponse> obtenerAuditoriaPorAccion(String accion) {
        return jpaRepository.findByAccionOrderByFechaAuditoriaDesc(accion)
                .stream()
                .map(mapper::toResponse)
                .toList();
    }

    @Override
    public List<NominaAuditoriaResponse> obtenerAuditoriaPorUsuario(String usuario) {
        return jpaRepository.findByUsuarioAuditoriaOrderByFechaAuditoriaDesc(usuario)
                .stream()
                .map(mapper::toResponse)
                .toList();
    }
}
