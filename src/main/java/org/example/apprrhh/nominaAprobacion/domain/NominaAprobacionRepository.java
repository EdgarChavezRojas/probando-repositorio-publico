package org.example.apprrhh.nominaAprobacion.domain;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.Optional;

public interface NominaAprobacionRepository {
    NominaAprobacion save(NominaAprobacion entity);
    Optional<NominaAprobacion> findById(Long id);
    void deleteById(Long id);
    Page<NominaAprobacion> findAll(Pageable pageable);
    Page<NominaAprobacion> findByNomina_IdNomina(Long idNomina, Pageable pageable);
    boolean existsByNomina_IdNominaAndPaso_IdPaso(Long idNomina, Long idPaso);
    Page<NominaAprobacion> findByUsuario_IdUsuarioAndFechaBetween(
            Long idUsuario, LocalDateTime desde, LocalDateTime hasta, Pageable pageable);
}
