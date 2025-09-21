package org.example.apprrhh.comprobanteContable.adapters.out;

import lombok.RequiredArgsConstructor;
import org.example.apprrhh.comprobanteContable.domain.ComprobanteContable;
import org.example.apprrhh.comprobanteContable.domain.ComprobanteContableRepository;
import org.example.apprrhh.comprobanteContable.domain.EstadoComprobante;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class ComprobanteContableRepositoryAdapter implements ComprobanteContableRepository {

    private final ComprobanteContableJpaRepository jpa;

    @Override
    public ComprobanteContable save(ComprobanteContable entity) {
        return jpa.save(entity);
    }

    @Override
    public Optional<ComprobanteContable> findById(Long id) {
        return jpa.findById(id);
    }

    @Override
    public void deleteById(Long id) {
        jpa.deleteById(id);
    }

    @Override
    public Page<ComprobanteContable> findAll(Pageable pageable) {
        return jpa.findAll(pageable);
    }

    @Override
    public Page<ComprobanteContable> findByEstado(EstadoComprobante estado, Pageable pageable) {
        return jpa.findByEstado(estado, pageable);
    }

    @Override
    public Page<ComprobanteContable> findByFechaBetween(LocalDate desde, LocalDate hasta, Pageable pageable) {
        return jpa.findByFechaBetween(desde, hasta, pageable);
    }

    @Override
    public Page<ComprobanteContable> findByNomina_IdNomina(Long idNomina, Pageable pageable) {
        return jpa.findByNomina_IdNomina(idNomina, pageable);
    }
}