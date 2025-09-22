package org.example.apprrhh.LogSistema.adapters.out;

import org.example.apprrhh.LogSistema.domain.LogSistema;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;

public interface LogSistemaJpaRepository extends JpaRepository<LogSistema, Long> {

    @Query("""
            SELECT l FROM LogSistema l
            WHERE (:desde IS NULL OR l.fecha >= :desde)
              AND (:hasta IS NULL OR l.fecha <= :hasta)
              AND (:modulo IS NULL OR UPPER(l.modulo) = UPPER(:modulo))
              AND (:nivel IS NULL OR UPPER(l.nivel) = UPPER(:nivel))""")
    Page<LogSistema> buscar(@Param("desde") LocalDateTime desde,
                            @Param("hasta") LocalDateTime hasta,
                            @Param("modulo") String modulo,
                            @Param("nivel") String nivel,
                            Pageable pageable);
}

