package org.example.apprrhh.reglasHorasExtra.adapters.out;

import lombok.RequiredArgsConstructor;
import org.example.apprrhh.reglasHorasExtra.domain.ReglaHorasExtra;
import org.example.apprrhh.reglasHorasExtra.domain.ReglaHorasExtraRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class ReglaHorasExtrasAdapterRepository implements ReglaHorasExtraRepository {
    private final ReglaHorasExtraJpaRepository reglaJpaRepository;

    @Override
    public Page<ReglaHorasExtra> findAll(Pageable pageable) {
        return reglaJpaRepository.findAll(pageable);
    }

    @Override
    public Optional<ReglaHorasExtra> findById(Long id) {
        return reglaJpaRepository.findById(id);
    }

    @Override
    public ReglaHorasExtra save(ReglaHorasExtra regla) {
        return reglaJpaRepository.save(regla);
    }

    @Override
    public void deleteById(Long id) {
        reglaJpaRepository.deleteById(id);
    }

    @Override
    public boolean existsByDiaTipoIgnoreCase(String diaTipo) {
        return reglaJpaRepository.existsByDiaTipoIgnoreCase(diaTipo);
    }

    @Override
    public Optional<ReglaHorasExtra> findByDiaTipoIgnoreCase(String diaTipo) {
        return reglaJpaRepository.findByDiaTipoIgnoreCase(diaTipo);
    }
}
