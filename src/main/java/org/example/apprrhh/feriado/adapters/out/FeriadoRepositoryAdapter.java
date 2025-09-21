package org.example.apprrhh.feriado.adapters.out;

import lombok.RequiredArgsConstructor;
import org.example.apprrhh.feriado.domain.Feriado;
import org.example.apprrhh.feriado.domain.FeriadoRepository;
import org.example.apprrhh.sucursal.domain.Sucursal;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class FeriadoRepositoryAdapter  implements FeriadoRepository {
    private final FeriadoJpaRepository feriadoJpaRepository;


    @Override
    public Optional<Feriado> findById(Long id) {
        return feriadoJpaRepository.findById(id);
    }

    @Override
    public Feriado save(Feriado feriado) {
        return feriadoJpaRepository.save(feriado);
    }

    @Override
    public void deleteById(Long id) {
        feriadoJpaRepository.deleteById(id);
    }

    @Override
    public boolean existsByPaisAndFecha(String pais, LocalDate fecha) {
        return feriadoJpaRepository.existsByPaisAndFecha(pais, fecha);
    }

    @Override
    public boolean existsBySucursalIdAndFecha(Long sucursalId, LocalDate fecha) {
        return feriadoJpaRepository.existsBySucursalIdAndFecha(sucursalId, fecha);
    }

    @Override
    public Page<Feriado> findByPais(String pais, Pageable Pageable) {
        return feriadoJpaRepository.findByPais(pais, Pageable);
    }

    @Override
    public Page<Feriado> findBySucursalId(Long sucursalId, Pageable pageable) {
        return feriadoJpaRepository.findBySucursal_IdSucursal(sucursalId, pageable);
    }

    @Override
    public List<Feriado> findAllList() {
        return feriadoJpaRepository.findAll();
    }

    @Override public Page<Feriado> findAll(Pageable pageable) { return feriadoJpaRepository.findAll(pageable); }
    @Override public Page<Feriado> byRango(LocalDate from, LocalDate to, Pageable pageable) { return feriadoJpaRepository.findByFechaBetween(from, to, pageable); }


}
