package org.example.apprrhh.feriado.domain;

import org.example.apprrhh.sucursal.domain.Sucursal;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface FeriadoRepository {
    Optional<Feriado> findById(Long idFeriado);
    Feriado save(Feriado feriado);
    void deleteById(Long idFeriado);
    boolean existsByPaisAndFecha(String pais, LocalDate fecha);
    boolean existsBySucursalIdAndFecha(Long idSucursal, LocalDate fecha);

    Page<Feriado> findByPais(String pais, Pageable pageable) ;
    Page<Feriado> findBySucursalId(Long idSucursal, Pageable pageable) ;

    List<Feriado> findAllList();

    Page<Feriado> findAll(Pageable pageable);
    Page<Feriado> byRango(LocalDate from, LocalDate to, Pageable pageable);

}
