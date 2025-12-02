package org.example.apprrhh.boletaPago.adapters.out;

import lombok.RequiredArgsConstructor;
import org.example.apprrhh.boletaPago.domain.BoletaPago;
import org.example.apprrhh.boletaPago.domain.BoletaPagoRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class BoletaPagoRepositoryAdapter implements BoletaPagoRepository {

    private final BoletaPagoJpaRepository jpa;

    @Override
    public BoletaPago save(BoletaPago entity) { return jpa.save(entity); }

    @Override
    public Optional<BoletaPago> findById(Long id) { return jpa.findById(id); }

    @Override
    public void deleteById(Long id) { jpa.deleteById(id); }

    @Override
    public boolean existsById(Long id) { return jpa.existsById(id); }

    @Override
    public Page<BoletaPago> findAll(Pageable pageable) { return jpa.findAll(pageable); }

    @Override
    public Page<BoletaPago> findByEmpleadoNroDoc(String nroDocumento, Pageable pageable) {
        return jpa.findByEmpleado_NroDoc(nroDocumento, pageable);
    }

    @Override
    public boolean existsByNominaAndEmpleado(Long idNomina, Long idEmpleado) {
        return jpa.existsByNomina_IdNominaAndEmpleado_IdEmpleado(idNomina, idEmpleado);
    }
    @Override
    public boolean existsByIdNomina(Long idNomina) {
        return jpa.existsByNomina_IdNomina(idNomina);
    }


    @Override
    public Page<BoletaPago> findByNomina(Long idNomina, Pageable pageable) {
        return jpa.findByNomina_IdNomina(idNomina, pageable);
    }
}