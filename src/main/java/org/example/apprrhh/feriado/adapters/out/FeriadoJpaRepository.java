package org.example.apprrhh.feriado.adapters.out;

import org.example.apprrhh.feriado.domain.Feriado;
import org.example.apprrhh.sucursal.domain.Sucursal;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;


public interface FeriadoJpaRepository extends JpaRepository<Feriado, Long> {
    boolean existsByPaisAndFecha(String pais, LocalDate fecha);
    @Query("SELECT COUNT(f) > 0 FROM Feriado f WHERE f.sucursal.idSucursal = :sucursalId AND f.fecha = :fecha")
    boolean existsBySucursalIdAndFecha(@Param("sucursalId") Long sucursalId, @Param("fecha") LocalDate fecha);


    Page<Feriado> findByPais(String pais, Pageable pageable) ;


    Page<Feriado> findByFechaBetween(LocalDate from, LocalDate to, Pageable pageable);
    Page<Feriado> findBySucursal_IdSucursal(Long sucursalId, Pageable pageable);
}