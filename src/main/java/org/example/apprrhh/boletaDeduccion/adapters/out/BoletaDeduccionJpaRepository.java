package org.example.apprrhh.boletaDeduccion.adapters.out;

import org.example.apprrhh.boletaDeduccion.domain.BoletaDeduccion;
import org.example.apprrhh.boletaDeduccion.domain.BoletaDeduccionId;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BoletaDeduccionJpaRepository extends JpaRepository<BoletaDeduccion, BoletaDeduccionId> {
}
