package org.example.apprrhh.nominaAprobacion.adapters.out;

import lombok.RequiredArgsConstructor;
import org.example.apprrhh.nominaAprobacion.domain.NominaAprobacion;
import org.example.apprrhh.nominaAprobacion.domain.NominaAprobacionRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class NominaAprobacionRepositoryAdapter implements NominaAprobacionRepository {
    private final NominaAprobacionJpaRepository jpaRepository;
    @Override
    public NominaAprobacion save(NominaAprobacion entity) {
        return jpaRepository.save(entity);
    }

    @Override
    public Optional<NominaAprobacion> findById(Long id) {
        return jpaRepository.findById(id);
    }

    @Override
    public void deleteById(Long id) {
        jpaRepository.deleteById(id);
    }

    @Override
    public Page<NominaAprobacion> findAll(Pageable pageable) {
        return jpaRepository.findAll(pageable);
    }

    @Override
    public Page<NominaAprobacion> findByNomina_IdNomina(Long idNomina, Pageable pageable) {
        return jpaRepository.findByNomina_IdNomina(idNomina, pageable);
    }

    @Override
    public boolean existsByNomina_IdNominaAndPaso_IdPaso(Long idNomina, Long idPaso) {
        return jpaRepository.existsByNomina_IdNominaAndPaso_IdPaso(idNomina, idPaso);
    }

    @Override
    public Page<NominaAprobacion> findByUsuario_IdUsuarioAndFechaBetween(Long idUsuario, LocalDateTime desde, LocalDateTime hasta, Pageable pageable) {
        return jpaRepository.findByUsuario_IdUsuarioAndFechaBetween(idUsuario, desde, hasta, pageable);
    }
}
