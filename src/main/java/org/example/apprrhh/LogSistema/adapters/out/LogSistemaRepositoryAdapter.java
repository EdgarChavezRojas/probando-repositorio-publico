package org.example.apprrhh.LogSistema.adapters.out;

import lombok.RequiredArgsConstructor;
import org.example.apprrhh.LogSistema.domain.LogSistema;
import org.example.apprrhh.LogSistema.domain.LogSistemaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Optional;

@Component

public class LogSistemaRepositoryAdapter implements LogSistemaRepository {

    private final LogSistemaJpaRepository jpa;

    public LogSistemaRepositoryAdapter(LogSistemaJpaRepository jpa) {
        this.jpa = jpa;
        System.out.println("[DEBUG] LogSistemaRepositoryAdapter inicializado. jpa=" + jpa);
    }

    @Override
    public LogSistema save(LogSistema log) {
        System.out.println("[DEBUG] Guardando log en LogSistemaRepositoryAdapter: " + log);
        return jpa.save(log);
    }

    @Override
    public Optional<LogSistema> findById(Long id) {
        return jpa.findById(id);
    }

    @Override
    public void deleteById(Long id) {
        jpa.deleteById(id);
    }

    @Override
    public Page<LogSistema> findAll(Pageable pageable) {
        return jpa.findAll(pageable);
    }

    @Override
    public Page<LogSistema> buscar(LocalDateTime desde, LocalDateTime hasta, String modulo, String nivel, Pageable pageable) {
        return jpa.buscar(desde, hasta, modulo, nivel, pageable);
    }
}
