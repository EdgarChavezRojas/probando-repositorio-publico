package org.example.apprrhh.boletaEgreso.adapters.out;

import org.example.apprrhh.boletaEgreso.domain.BoletaEgreso;
import org.example.apprrhh.boletaEgreso.domain.BoletaEgresoId;
import org.example.apprrhh.egresoEmpleado.application.dto.ConsolidadoEgresoDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface BoletaEgresoJpaRepository extends JpaRepository<BoletaEgreso, BoletaEgresoId> {
    Page<BoletaEgreso> findByBoletaPago_IdBoletaPago(Long idBoleta, Pageable pageable);

    Page<BoletaEgreso> findByEgresoEmpleado_IdEgreso(Long egresoEmpleadoIdEgreso, Pageable pageable);

    boolean existsByIdBoletaEgreso_IdBoletaAndIdBoletaEgreso_IdEgreso(Long idBoleta, Long idEgreso);

    List<BoletaEgreso> findByBoletaPago_IdBoletaPago(Long boletaPagoIdBoletaPago);
    @Query("""
    SELECT new org.example.apprrhh.egresoEmpleado.application.dto.ConsolidadoEgresoDTO(
        e.empleado.idEmpleado,
        e.empleado.nroDoc,
        SUM(be.monto),
        e.periodo
    )
    FROM BoletaEgreso be
    JOIN be.egresoEmpleado e
    WHERE e.empleado.idEmpleado = :idEmpleado
    GROUP BY e.empleado.idEmpleado, e.empleado.nroDoc, e.periodo
""")
    List<ConsolidadoEgresoDTO> obtenerConsolidadoPorEmpleado(@Param("idEmpleado") Long idEmpleado);
}
