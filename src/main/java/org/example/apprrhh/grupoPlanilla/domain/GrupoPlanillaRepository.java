package org.example.apprrhh.grupoPlanilla.domain;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface GrupoPlanillaRepository {
    GrupoPlanilla save(GrupoPlanilla entity);

    Optional<GrupoPlanilla> findById(Long idGrupo);

    Page<GrupoPlanilla> findAll(Pageable pageable);

    void deleteById(Long idGrupo);

    boolean existsById(Long idGrupo);


    Page<GrupoPlanilla> findByNombreContainingIgnoreCase(String nombre, Pageable pageable);

    Page<GrupoPlanilla> findBySucursalId(Long idSucursal, Pageable pageable);

    Page<GrupoPlanilla> findByTipoCiclo(TipoCiclo tipoCiclo, Pageable pageable);

    boolean existsNombreBySucursal(Long idSucursal, String nombre);
    
    Optional<GrupoPlanilla> findByIdWithEmpleados(Long id);
}
