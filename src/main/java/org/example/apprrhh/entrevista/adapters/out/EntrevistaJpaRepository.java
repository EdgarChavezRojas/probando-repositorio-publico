package org.example.apprrhh.entrevista.adapters.out;

import org.example.apprrhh.entrevista.domain.Entrevista;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EntrevistaJpaRepository extends JpaRepository<Entrevista, Long> {
    Page<Entrevista> findByProcesoIdProceso(Long idProceso, Pageable pageable);
}
