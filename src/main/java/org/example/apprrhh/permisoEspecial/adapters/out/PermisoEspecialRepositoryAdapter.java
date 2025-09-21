package org.example.apprrhh.permisoEspecial.adapters.out;

import lombok.RequiredArgsConstructor;
import org.example.apprrhh.permisoEspecial.domain.PermisoEspecial;
import org.example.apprrhh.permisoEspecial.domain.PermisoEspecialRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class PermisoEspecialRepositoryAdapter implements PermisoEspecialRepository {

    private final PermisoEspecialJpaRepository jpaRepository;

    @Override
    public PermisoEspecial save(PermisoEspecial permiso) {
        return jpaRepository.save(permiso);
    }

    @Override
    public Optional<PermisoEspecial> findById(Long id) {
        return jpaRepository.findById(id);
    }

    @Override
    public Page<PermisoEspecial> findAll(Pageable pageable) {
        return jpaRepository.findAll(pageable);
    }

    @Override
    public void deleteById(Long id) {
        jpaRepository.deleteById(id);
    }

    @Override
    public Page<PermisoEspecial> findByEmpleadoId(Long idEmpleado, Pageable pageable) {
        return jpaRepository.findByEmpleado_IdEmpleado(idEmpleado, pageable);
    }

    @Override
    public Page<PermisoEspecial> findByRangoFecha(LocalDate desde, LocalDate hasta, Pageable pageable) {
        return jpaRepository.findByDesdeLessThanEqualAndHastaGreaterThanEqual(desde, hasta, pageable);
    }
}