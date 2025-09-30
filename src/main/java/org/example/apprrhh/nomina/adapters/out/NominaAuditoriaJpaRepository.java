package org.example.apprrhh.nomina.adapters.out;

import org.example.apprrhh.nomina.domain.NominaAuditoria;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;


@Repository
public interface NominaAuditoriaJpaRepository extends JpaRepository<NominaAuditoria, Long> {


    List<NominaAuditoria> findByIdNominaOrderByFechaAuditoriaDesc(Long idNomina);


    Page<NominaAuditoria> findByIdNominaOrderByFechaAuditoriaDesc(Long idNomina, Pageable pageable);

    @Query("SELECT na FROM NominaAuditoria na WHERE na.fechaAuditoria BETWEEN :desde AND :hasta ORDER BY na.fechaAuditoria DESC")
    List<NominaAuditoria> findByFechaAuditoriaBetween(@Param("desde") LocalDateTime desde, @Param("hasta") LocalDateTime hasta);

    List<NominaAuditoria> findByAccionOrderByFechaAuditoriaDesc(String accion);

    List<NominaAuditoria> findByUsuarioAuditoriaOrderByFechaAuditoriaDesc(String usuarioAuditoria);

    @Query("SELECT na FROM NominaAuditoria na WHERE na.idNomina = :idNomina AND na.fechaAuditoria BETWEEN :desde AND :hasta ORDER BY na.fechaAuditoria DESC")
    List<NominaAuditoria> findByIdNominaAndFechaAuditoriaBetween(
            @Param("idNomina") Long idNomina,
            @Param("desde") LocalDateTime desde,
            @Param("hasta") LocalDateTime hasta
    );
}
