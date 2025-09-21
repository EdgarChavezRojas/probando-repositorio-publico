package org.example.apprrhh.pasoFlujo.adapters.out;

import lombok.RequiredArgsConstructor;
import org.example.apprrhh.pasoFlujo.domain.PasoFlujo;
import org.example.apprrhh.pasoFlujo.domain.PasoFlujoRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.util.Optional;
@Component
@RequiredArgsConstructor
public class PasoFlujoRepositoryAdapter  implements PasoFlujoRepository {
    private final PasoFlujoJpaRepository jpaRepository;

    @Override
    public PasoFlujo save(PasoFlujo entity) {
        return jpaRepository.save(entity);
    }

    @Override
    public Optional<PasoFlujo> findById(Long id) {
        return jpaRepository.findById(id);
    }

    @Override
    public void deleteById(Long id) {
        jpaRepository.deleteById(id);
    }

    @Override
    public Page<PasoFlujo> findAll(Pageable pageable) {
        return jpaRepository.findAll(pageable);
    }

    @Override
    public Page<PasoFlujo> findByFlujo(Long idFlujo, Pageable pageable) {
        return jpaRepository.findByFlujoAprobacion_IdFlujoAprobacionOrderByOrdenAsc(idFlujo, pageable);
    }

    @Override
    public boolean existsByFlujoAndOrden(Long idFlujo, Integer orden) {
        return jpaRepository.existsByFlujoAprobacion_IdFlujoAprobacionAndOrden(idFlujo, orden);
    }
}
