package org.example.apprrhh.boletaDeduccion.domain;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface BoletaDeduccionRepository {
    BoletaDeduccion save(BoletaDeduccion entity);
    Optional<BoletaDeduccion> findById(BoletaDeduccionId id);
    Page<BoletaDeduccion> findAll(Pageable pageable);
    void deleteById(BoletaDeduccionId id);
}
