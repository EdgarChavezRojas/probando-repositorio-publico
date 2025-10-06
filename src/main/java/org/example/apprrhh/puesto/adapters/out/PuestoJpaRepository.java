package org.example.apprrhh.puesto.adapters.out;

import org.example.apprrhh.puesto.domain.Puesto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PuestoJpaRepository extends JpaRepository<Puesto, Long> {
    boolean existsByTituloAndNivel(String titulo, String nivel);

    Puesto findByTituloAndNivel(String titulo, String nivel);

    Page<Puesto> findByEstado(Boolean estado, Pageable pageable);
}
