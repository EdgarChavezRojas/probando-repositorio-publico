package org.example.apprrhh.boletaIngreso.adapters.out;

import org.example.apprrhh.boletaIngreso.domain.BoletaIngreso;
import org.example.apprrhh.boletaIngreso.domain.BoletaIngresoId;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;

public interface BoletaIngresoJpaRepository extends JpaRepository<BoletaIngreso, BoletaIngresoId> {
    Page<BoletaIngreso> findByBoletaPago_IdBoletaPago(Long idBoleta, Pageable pageable);

    Page<BoletaIngreso> findByIngresoEmpleado_IdIngreso(Long idIngreso, Pageable pageable);

    @Query("""
        SELECT SUM(bi.monto)\s
        FROM BoletaIngreso bi\s
        WHERE bi.boletaPago.idBoletaPago = :idBoleta
   \s""")
    BigDecimal obtenerConsolidadoPorBoleta(@Param("idBoleta") Long idBoleta);

    // 1. Consolidado por IngresoEmpleado
    @Query("""
        SELECT SUM(bi.monto)\s
        FROM BoletaIngreso bi\s
        WHERE bi.ingresoEmpleado.idIngreso = :idIngreso
   \s""")
    BigDecimal obtenerConsolidadoPorIngreso(@Param("idIngreso") Long idIngreso);

    // 6. Filtros avanzados
    Page<BoletaIngreso> findByMontoBetween(BigDecimal min, BigDecimal max, Pageable pageable);

    @Query("""
        SELECT bi FROM BoletaIngreso bi\s
        WHERE bi.ingresoEmpleado.fecha BETWEEN :desde AND :hasta
   \s""")
    Page<BoletaIngreso> findByPeriodo(@Param("desde") LocalDate desde,
                                      @Param("hasta") LocalDate hasta,
                                      Pageable pageable);

    @Query("""
        SELECT bi FROM BoletaIngreso bi
        WHERE bi.ingresoEmpleado.empleado.sucursal.idSucursal = :idSucursal
    """)
    Page<BoletaIngreso> findBySucursal(@Param("idSucursal") Long idSucursal, Pageable pageable);
}
