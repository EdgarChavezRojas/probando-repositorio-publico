package org.example.apprrhh.LogSistema.domain;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.Optional;

public interface LogSistemaRepository {
    LogSistema save(LogSistema log);
    Optional<LogSistema> findById(Long id);
    void deleteById(Long id);
    Page<LogSistema> findAll(Pageable pageable);

    Page<LogSistema> buscar(LocalDateTime desde,
                             LocalDateTime hasta,
                             String modulo,
                             String nivel,
                             Pageable pageable);
}

