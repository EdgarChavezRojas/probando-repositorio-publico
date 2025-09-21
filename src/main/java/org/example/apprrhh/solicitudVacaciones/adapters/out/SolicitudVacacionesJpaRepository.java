package org.example.apprrhh.solicitudVacaciones.adapters.out;

import org.example.apprrhh.solicitudVacaciones.domain.EstadoSolicitudVacaciones;
import org.example.apprrhh.solicitudVacaciones.domain.SolicitudVacaciones;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;

public interface SolicitudVacacionesJpaRepository extends JpaRepository<SolicitudVacaciones,Long> {
    Page<SolicitudVacaciones> findByEmpleado_IdEmpleado(Long idEmpleado, Pageable pageable);
    Page<SolicitudVacaciones> findByEstado(EstadoSolicitudVacaciones estado, Pageable pageable);

    @Query("select s from SolicitudVacaciones s where s.desde <= :hasta and s.hasta >= :desde")
    Page<SolicitudVacaciones> findOverlapping(@Param("desde") LocalDate desde,
                                              @Param("hasta") LocalDate hasta,
                                              Pageable pageable);
}
