package org.example.apprrhh.flujoAprobacion.adapters.out;

import lombok.RequiredArgsConstructor;
import org.example.apprrhh.flujoAprobacion.domain.FlujoAprobacion;
import org.example.apprrhh.flujoAprobacion.domain.FlujoAprobacionRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;


import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class FlujoAprobacionRepositoryAdapter implements FlujoAprobacionRepository {

    private final FlujoAprobacionJpaRepository jpa;

    @Override
    public FlujoAprobacion save(FlujoAprobacion flujo) {
        return jpa.save(flujo);
    }

    @Override
    public Optional<FlujoAprobacion> findById(Long id) {
        return jpa.findById(id);
    }

    @Override
    public Page<FlujoAprobacion> findAll(Pageable pageable) {
        return jpa.findAll(pageable);
    }

    @Override
    public void deleteById(Long id) {
        jpa.deleteById(id);
    }
}
