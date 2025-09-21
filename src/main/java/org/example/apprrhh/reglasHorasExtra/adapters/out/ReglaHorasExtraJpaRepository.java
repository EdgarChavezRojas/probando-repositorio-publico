package org.example.apprrhh.reglasHorasExtra.adapters.out;

import org.example.apprrhh.reglasHorasExtra.domain.ReglaHorasExtra;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ReglaHorasExtraJpaRepository extends JpaRepository<ReglaHorasExtra,Long> {
    boolean existsByDiaTipoIgnoreCase(String diaTipo);
    Optional<ReglaHorasExtra> findByDiaTipoIgnoreCase(String diaTipo);
}
