package org.example.apprrhh.Deduccion.application;

import lombok.RequiredArgsConstructor;
import org.example.apprrhh.Deduccion.application.dto.DeduccionDTO;
import org.example.apprrhh.Deduccion.application.dto.DeduccionRequest;
import org.example.apprrhh.Deduccion.application.mapper.DeduccionMapper;
import org.example.apprrhh.Deduccion.domain.Deduccion;
import org.example.apprrhh.Deduccion.domain.DeduccionRepository;
import org.example.apprrhh.Deduccion.infrastructure.DeduccionBusinessException;
import org.example.apprrhh.shared.infrastructure.ValidationUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class DeduccionService {
    private final DeduccionRepository deduccionRepository;
    private final DeduccionMapper deduccionMapper;
    private static final double PORCENTAJE_MAXIMO = 100.0;
    @Transactional(readOnly = true)
    public Page<DeduccionDTO> findAll(Pageable pageable) {
        return deduccionRepository.findAll(pageable)

                .map(deduccionMapper::toDto)
                ;
    }

    @Transactional(readOnly = true)
    public Optional<DeduccionDTO> findById(Long id) {
        return deduccionRepository.findById(id)
                .map(deduccionMapper::toDto);
    }

    @Transactional
    public DeduccionDTO create(DeduccionRequest request) {
        DeduccionRequest requestSanitizado = sanitizarRequest(request);
        validateDeduccionBusinessRules(requestSanitizado);
        Deduccion deduccion = deduccionMapper.toEntity(requestSanitizado);
        deduccion = deduccionRepository.save(deduccion);
        return deduccionMapper.toDto(deduccion);
    }
    @Transactional
    public Optional<DeduccionDTO> update(Long id, DeduccionRequest request) {
        DeduccionRequest requestSanitizado = sanitizarRequest(request);
        validateDeduccionBusinessRules(requestSanitizado);
        return deduccionRepository.findById(id)
                .map(deduccion -> {
                    deduccionMapper.updateEntityFromRequest(requestSanitizado, deduccion);
                    Deduccion updatedDeduccion = deduccionRepository.save(deduccion);
                    return deduccionMapper.toDto(updatedDeduccion);
                });
    }
    @Transactional
    public void deleteById(Long id) {
        deduccionRepository.deleteById(id);
    }

    private void validateDeduccionBusinessRules(DeduccionRequest request) {

        if ((request.porcentaje() == null || request.porcentaje() <= 0) &&
                (request.montoFijo() == null || request.montoFijo() <= 0)) {
            throw new DeduccionBusinessException("Debe especificar al menos un porcentaje o monto fijo positivo");
        }


        if (request.porcentaje() != null && request.porcentaje() > PORCENTAJE_MAXIMO) {
            throw new DeduccionBusinessException(
                    String.format("El porcentaje no puede ser mayor a %.2f%%", PORCENTAJE_MAXIMO)
            );
        }


        if ("AFP".equalsIgnoreCase(request.nombre()) && (request.porcentaje() == null || request.porcentaje() <= 0)) {
            throw new DeduccionBusinessException("Las deducciones AFP deben tener un porcentaje definido");
        }


        if (request.montoFijo() != null && request.montoFijo() < 0) {
            throw new DeduccionBusinessException("El monto fijo no puede ser negativo");
        }
    }
    private DeduccionRequest sanitizarRequest(DeduccionRequest request) {
        String nombreSanitizado = ValidationUtils.sanitizeXSS(request.nombre());
        String tipoSanitizado = ValidationUtils.sanitizeXSS(request.tipo());
        return new DeduccionRequest(
                nombreSanitizado,
                tipoSanitizado,
                request.porcentaje(),
                request.montoFijo()
        );
    }
}