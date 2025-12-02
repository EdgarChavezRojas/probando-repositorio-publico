package org.example.apprrhh.grupoPlanilla.adapters.out;

import org.example.apprrhh.grupoPlanilla.domain.GrupoPlanilla;
import org.example.apprrhh.grupoPlanilla.domain.TipoCiclo;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface GrupoPlanillaJpaRepository extends JpaRepository<GrupoPlanilla, Long> {
    Page<GrupoPlanilla> findByNombreContainingIgnoreCase(String nombre, Pageable pageable);
    Page<GrupoPlanilla> findBySucursal_IdSucursal(Long idSucursal, Pageable pageable);
    Page<GrupoPlanilla> findByTipoCiclo(TipoCiclo tipoCiclo, Pageable pageable);
    boolean existsBySucursal_IdSucursalAndNombreIgnoreCase(Long idSucursal, String nombre);
    
    @Query("SELECT DISTINCT g FROM GrupoPlanilla g LEFT JOIN FETCH g.empleadoGrupos eg LEFT JOIN FETCH eg.empleado WHERE g.idGrupoPlanilla = :id")
    Optional<GrupoPlanilla> findByIdWithEmpleados(@Param("id") Long id);
}
