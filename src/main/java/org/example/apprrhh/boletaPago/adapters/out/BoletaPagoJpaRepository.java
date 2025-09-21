package org.example.apprrhh.boletaPago.adapters.out;

import org.example.apprrhh.boletaPago.domain.BoletaPago;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BoletaPagoJpaRepository extends JpaRepository<BoletaPago,Long> {
    Page<BoletaPago> findByEmpleado_NroDoc(String empleadoNroDoc, Pageable pageable);
    boolean existsByNomina_IdNominaAndEmpleado_IdEmpleado(Long idNomina, Long idEmpleado);
    boolean existsByNomina_IdNomina(Long idNomina);
    List<BoletaPago> findByNomina_IdNomina(Long idNomina);
    Page<BoletaPago> findByNomina_IdNomina(Long idNomina, Pageable pageable);
}
