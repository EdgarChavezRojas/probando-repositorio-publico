package org.example.apprrhh.pasoFlujo.adapters.out;

import org.example.apprrhh.pasoFlujo.domain.PasoFlujo;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PasoFlujoJpaRepository extends JpaRepository<PasoFlujo,Long> {
    Page<PasoFlujo> findByFlujoAprobacion_IdFlujoAprobacionOrderByOrdenAsc(Long flujoIdFlujoAprobacion, Pageable pageable);
    boolean existsByFlujoAprobacion_IdFlujoAprobacionAndOrden(Long flujoIdFlujoAprobacion, Integer orden);
}
