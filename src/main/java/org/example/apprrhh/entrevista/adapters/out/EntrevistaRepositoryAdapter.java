package org.example.apprrhh.entrevista.adapters.out;


import lombok.RequiredArgsConstructor;
import org.example.apprrhh.entrevista.domain.Entrevista;
import org.example.apprrhh.entrevista.domain.EntrevistaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class EntrevistaRepositoryAdapter implements EntrevistaRepository {

    private final EntrevistaJpaRepository repository;
    @Override
    public Entrevista save(Entrevista entrevista) {
        return repository.save(entrevista);
    }
    @Override
    public Optional<Entrevista> findById(Long id) {
        return repository.findById(id);
    }
    @Override
    public Page<Entrevista> findAll(Pageable pageable) {
        return repository.findAll(pageable);
    }
    @Override
    public void deleteById(Long id) {
        repository.deleteById(id);
    }

    @Override
    public boolean existsById(Long id) {
        return repository.existsById(id);
    }
    @Override
    public Page<Entrevista> findByProcesoId(Long idProceso, Pageable pageable) {
        return repository.findByProcesoIdProceso(idProceso, pageable);
    }
}