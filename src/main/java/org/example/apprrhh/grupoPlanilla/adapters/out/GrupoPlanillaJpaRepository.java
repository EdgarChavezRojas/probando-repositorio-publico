package org.example.apprrhh.grupoPlanilla.adapters.out;

import org.example.apprrhh.grupoPlanilla.domain.GrupoPlanilla;
import org.example.apprrhh.grupoPlanilla.domain.TipoCiclo;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface GrupoPlanillaJpaRepository extends JpaRepository<GrupoPlanilla, Long> {
    Page<GrupoPlanilla> findByNombreContainingIgnoreCase(String nombre, Pageable pageable);
    Page<GrupoPlanilla> findBySucursal_IdSucursal(Long idSucursal, Pageable pageable);
    Page<GrupoPlanilla> findByTipoCiclo(TipoCiclo tipoCiclo, Pageable pageable);
    boolean existsBySucursal_IdSucursalAndNombreIgnoreCase(Long idSucursal, String nombre);
}
