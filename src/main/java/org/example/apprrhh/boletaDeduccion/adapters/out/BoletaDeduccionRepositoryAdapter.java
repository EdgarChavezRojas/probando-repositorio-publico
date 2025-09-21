package org.example.apprrhh.boletaDeduccion.adapters.out;

import lombok.RequiredArgsConstructor;
import org.example.apprrhh.boletaDeduccion.domain.BoletaDeduccion;
import org.example.apprrhh.boletaDeduccion.domain.BoletaDeduccionId;
import org.example.apprrhh.boletaDeduccion.domain.BoletaDeduccionRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
@RequiredArgsConstructor
public class BoletaDeduccionRepositoryAdapter implements BoletaDeduccionRepository {

    private final BoletaDeduccionJpaRepository jpaRepository;



    @Override
    public BoletaDeduccion save(BoletaDeduccion entity) {
        return jpaRepository.save(entity);
    }

    @Override
    public Optional<BoletaDeduccion> findById(BoletaDeduccionId id) {
        return jpaRepository.findById(id);
    }

    @Override
    public Page<BoletaDeduccion> findAll(Pageable pageable) {
        return jpaRepository.findAll(pageable);
    }

    @Override
    public void deleteById(BoletaDeduccionId id) {
        jpaRepository.deleteById(id);
    }
}