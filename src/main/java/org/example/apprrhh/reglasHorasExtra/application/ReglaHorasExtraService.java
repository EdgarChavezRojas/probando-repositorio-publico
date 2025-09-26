package org.example.apprrhh.reglasHorasExtra.application;

import lombok.RequiredArgsConstructor;
import org.example.apprrhh.reglasHorasExtra.application.dto.CalculoHorasExtraDTO;
import org.example.apprrhh.reglasHorasExtra.application.dto.CalculoRequest;
import org.example.apprrhh.reglasHorasExtra.application.dto.ReglaHorasExtraDTO;
import org.example.apprrhh.reglasHorasExtra.application.dto.ReglaHorasExtraRequest;
import org.example.apprrhh.reglasHorasExtra.application.mapper.ReglaHorasExtraMapper;
import org.example.apprrhh.reglasHorasExtra.domain.ReglaHorasExtra;
import org.example.apprrhh.reglasHorasExtra.domain.ReglaHorasExtraRepository;
import org.example.apprrhh.reglasHorasExtra.infrastructure.ReglaHorasExtraBusinessException;
import org.example.apprrhh.shared.infrastructure.ValidationUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class ReglaHorasExtraService {
    private final ReglaHorasExtraRepository reglaRepository;
    private final ReglaHorasExtraMapper reglaMapper;


    @Transactional(readOnly = true)
    public Page<ReglaHorasExtraDTO> findAll(Pageable pageable) {
        return reglaRepository.findAll(pageable)
                .map(reglaMapper::toDto);
    }

    @Transactional(readOnly = true)
    public Optional<ReglaHorasExtraDTO> findById(Long id) {
        return reglaRepository.findById(id)
                .map(reglaMapper::toDto);
    }

    @Transactional
    public ReglaHorasExtraDTO create(ReglaHorasExtraRequest request) {
        ReglaHorasExtraRequest safeRequest = sanitizeRequest(request);
        validateBusinessRules(safeRequest);
        validateConsistencyWithExistingRules(safeRequest);
        ReglaHorasExtra regla = reglaMapper.toEntity(safeRequest);
        regla = reglaRepository.save(regla);
        return reglaMapper.toDto(regla);
    }
    @Transactional
    public Optional<ReglaHorasExtraDTO> update(Long id, ReglaHorasExtraRequest request) {
        ReglaHorasExtraRequest safeRequest = sanitizeRequest(request);
        validateBusinessRules(safeRequest);
        return reglaRepository.findById(id)
                .map(regla -> {
                    reglaMapper.updateEntityFromRequest(safeRequest, regla);
                    ReglaHorasExtra updatedRegla = reglaRepository.save(regla);
                    return reglaMapper.toDto(updatedRegla);
                });
    }

    public void deleteById(Long id) {
        reglaRepository.deleteById(id);
    }


    @Transactional(readOnly = true)
    public ReglaHorasExtraDTO findByDiaTipo(String diaTipo) {
        return reglaRepository.findByDiaTipoIgnoreCase(diaTipo)
                .map(reglaMapper::toDto)
                .orElseThrow(() -> new ReglaHorasExtraBusinessException(
                        "No existe regla configurada para el tipo de día: " + diaTipo
                ));
    }

    @Transactional(readOnly = true)
    public CalculoHorasExtraDTO calcularPago(CalculoRequest request) {
        ReglaHorasExtra regla = reglaRepository.findByDiaTipoIgnoreCase(request.diaTipo())
                .orElseThrow(() -> new ReglaHorasExtraBusinessException(
                        "No existe regla configurada para: " + request.diaTipo()
                ));

        return calcularConRegla(request, regla);
    }


    @Transactional(readOnly = true)
    public int obtenerMinutosExtra(long minutosTrabajados, Long idReglaHoraExtra) {
        ReglaHorasExtra regla = reglaRepository.findById(idReglaHoraExtra)
                .orElseThrow(() -> new ReglaHorasExtraBusinessException(
                        "No existe regla configurada para el id: " + idReglaHoraExtra
                ));
        int minutosExtra = Math.toIntExact(Math.max(0, minutosTrabajados - regla.getUmbralMin()));
        minutosExtra = Math.min(minutosExtra, regla.getMaxMinDiario());
        return minutosExtra;
    }

    private void validateBusinessRules(ReglaHorasExtraRequest request) {
        if (request.umbralMin() < 0) {
            throw new ReglaHorasExtraBusinessException("El umbral mínimo no puede ser negativo");
        }

        if (request.factor() <= 1.0) {
            throw new ReglaHorasExtraBusinessException("El factor debe ser mayor a 1.0");
        }

        if (request.maxMinDiario() <= request.umbralMin()) {
            throw new ReglaHorasExtraBusinessException("El máximo diario debe ser mayor al umbral mínimo");
        }

        List<String> tiposPermitidos = List.of("laboral", "domingo", "feriado");
        if (!tiposPermitidos.contains(request.diaTipo().toLowerCase())) {
            throw new ReglaHorasExtraBusinessException("Tipo de día no válido. Use: laboral, domingo o feriado");
        }
    }

    private void validateConsistencyWithExistingRules(ReglaHorasExtraRequest request) {
        if (reglaRepository.existsByDiaTipoIgnoreCase(request.diaTipo())) {
            throw new ReglaHorasExtraBusinessException("Ya existe una regla para este tipo de día: " + request.diaTipo());
        }
    }


    private CalculoHorasExtraDTO calcularConRegla(CalculoRequest request, ReglaHorasExtra regla) {
        int minutosExtra = Math.max(0, request.minutosTrabajados() - regla.getUmbralMin());
        minutosExtra = Math.min(minutosExtra, regla.getMaxMinDiario());

        double pagoExtra = 0.0;
        if (minutosExtra > 0) {
            double horasExtra = minutosExtra / 60.0;
            pagoExtra = horasExtra * request.salarioHora() * regla.getFactor();
        }

        return new CalculoHorasExtraDTO(
                minutosExtra,
                regla.getFactor(),
                pagoExtra,
                reglaMapper.toDto(regla)
        );
    }
    private ReglaHorasExtraRequest sanitizeRequest(ReglaHorasExtraRequest request) {
        String diaTipo = ValidationUtils.sanitizeXSS(request.diaTipo());
        return new ReglaHorasExtraRequest(
                diaTipo,
                request.umbralMin(),
                request.factor(),
                request.maxMinDiario()
        );
    }
}