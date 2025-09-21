package org.example.apprrhh.permisoEspecial.domain;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface PermisoEspecialRepository {
    PermisoEspecial save(PermisoEspecial permiso);
    Optional<PermisoEspecial> findById(Long id);
    Page<PermisoEspecial> findAll(Pageable pageable);
    void deleteById(Long id);
    Page<PermisoEspecial> findByEmpleadoId(Long idEmpleado, Pageable pageable);
    Page<PermisoEspecial> findByRangoFecha(LocalDate desde, LocalDate hasta, Pageable pageable);
}