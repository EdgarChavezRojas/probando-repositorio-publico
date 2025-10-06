package org.example.apprrhh.departamento.adapters.out;

import lombok.RequiredArgsConstructor;
import org.example.apprrhh.departamento.domain.Departamento;
import org.example.apprrhh.departamento.domain.DepartamentoRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class DepartamentoRepositoryAdapter implements DepartamentoRepository {

    private final DepartamentoJpaRepository jpa;

    @Override
    public Departamento save(Departamento departamento) {
        return jpa.save(departamento);
    }

    @Override
    public Optional<Departamento> findById(Long id) {
        return jpa.findById(id);
    }

    @Override
    public Page<Departamento> findAll(Pageable pageable) {
        return jpa.findAll(pageable);
    }

    @Override
    public void deleteById(Long id) {
        jpa.deleteById(id);
    }

    @Override
    public boolean existsByNombre(String nombre) {
        return jpa.existsByNombre(nombre);
    }
    @Override
    public List<Departamento> findByNombre(String nombre) {
        return jpa.findByNombreContainingIgnoreCase(nombre);
    }

    @Override
    public Page<Departamento> findByEstado(Boolean estado, Pageable pageable) {
        return jpa.findByEstado(estado, pageable);
    }
}