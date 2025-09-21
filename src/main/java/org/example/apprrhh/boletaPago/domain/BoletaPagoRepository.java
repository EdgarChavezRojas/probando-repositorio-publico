package org.example.apprrhh.boletaPago.domain;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface BoletaPagoRepository {
    BoletaPago save(BoletaPago entity);
    Optional<BoletaPago> findById(Long id);
    void deleteById(Long id);
    boolean existsById(Long id);
    Page<BoletaPago> findAll(Pageable pageable);
    Page<BoletaPago> findByEmpleadoNroDoc(String nroDoc, Pageable pageable);
    boolean existsByNominaAndEmpleado(Long idNomina, Long idEmpleado);
    boolean existsByNomina_IdNomina(Long idNomina);
    List<BoletaPago> findByNomina(Long idNomina);
    Page<BoletaPago> findByNomina(Long idNomina, Pageable pageable);
}
