package org.example.apprrhh.reglaAsistencia.adapters.out;

import org.example.apprrhh.reglaAsistencia.domain.ReglaAsistencia;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ReglaAsistenciaJpaRepository extends JpaRepository<ReglaAsistencia,Long> {
}
