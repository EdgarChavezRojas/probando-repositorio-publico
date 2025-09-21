package org.example.apprrhh.solicitud.adapters.out;

import org.example.apprrhh.solicitud.application.dto.EstadisticaEstadoDTO;
import org.example.apprrhh.solicitud.domain.EstadoSolicitud;
import org.example.apprrhh.solicitud.domain.Solicitud;
import org.example.apprrhh.solicitud.domain.TipoSolicitud;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.List;

public interface SolicitudJpaRepository extends JpaRepository<Solicitud,Long> {
    Page<Solicitud> findByEmpleado_IdEmpleado(Long idEmpleado, Pageable pageable);

    Page<Solicitud> findByEstado(EstadoSolicitud estado, Pageable pageable);

    Page<Solicitud> findByTipo(TipoSolicitud tipo, Pageable pageable);
    Page<Solicitud> findByFechaSolicitudBetween(LocalDate desde, LocalDate hasta, Pageable pageable);
    Page<Solicitud> findByEmpleado_IdEmpleadoAndEstado(Long idEmpleado, EstadoSolicitud estado, Pageable pageable);


    @Query("""
        SELECT s.tipo, COUNT(s)
        FROM Solicitud s
        GROUP BY s.tipo
    """)
    List<Object[]> obtenerResumenPorTipo();

    @Query("""
        SELECT new org.example.apprrhh.solicitud.application.dto.EstadisticaEstadoDTO(
            s.estado,\s
            COUNT(s)
        )
        FROM Solicitud s
        GROUP BY s.estado
   \s""")
    List<EstadisticaEstadoDTO> countByEstado();

}
