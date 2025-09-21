package org.example.apprrhh.nominaAprobacion.adapters.out;

import org.example.apprrhh.nominaAprobacion.domain.NominaAprobacion;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;

public interface NominaAprobacionJpaRepository extends JpaRepository<NominaAprobacion, Long> {
    boolean existsByNomina_IdNominaAndPaso_IdPaso(Long idNomina, Long idPaso);

    Page<NominaAprobacion> findByNomina_IdNomina(Long idNomina, Pageable pageable);
    Page<NominaAprobacion> findByUsuario_IdUsuarioAndFechaBetween(Long idUsuario, LocalDateTime fecha, LocalDateTime fecha1,
            Pageable pageable
    );
}
