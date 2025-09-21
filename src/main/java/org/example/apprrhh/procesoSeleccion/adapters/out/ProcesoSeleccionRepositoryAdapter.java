package org.example.apprrhh.procesoSeleccion.adapters.out;

import lombok.RequiredArgsConstructor;
import org.example.apprrhh.procesoSeleccion.domain.ProcesoSeleccion;
import org.example.apprrhh.procesoSeleccion.domain.ProcesoSeleccionRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class ProcesoSeleccionRepositoryAdapter implements ProcesoSeleccionRepository {

    private final ProcesoSeleccionJpaRepository jpaRepository;

    @Override
    public ProcesoSeleccion save(ProcesoSeleccion entity) {
        return jpaRepository.save(entity);
    }

    @Override
    public Optional<ProcesoSeleccion> findById(Long id) {
        return jpaRepository.findById(id);
    }

    @Override
    public Page<ProcesoSeleccion> findAll(Pageable pageable) {
        return jpaRepository.findAll(pageable);
    }

    @Override
    public void deleteById(Long id) {
        jpaRepository.deleteById(id);
    }
}