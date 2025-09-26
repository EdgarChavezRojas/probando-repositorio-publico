package org.example.apprrhh.candidato.application;

import lombok.RequiredArgsConstructor;
import org.example.apprrhh.candidato.application.dto.CandidatoDTO;
import org.example.apprrhh.candidato.application.dto.CandidatoRequest;
import org.example.apprrhh.candidato.application.mapper.CandidatoMapper;
import org.example.apprrhh.candidato.domain.Candidato;
import org.example.apprrhh.candidato.domain.CandidatoRepository;
import org.example.apprrhh.candidato.infrastructure.CandidatoBusinessException;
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
public class CandidatoService {
    private final CandidatoRepository candidatoRepository;
    private final CandidatoMapper candidatoMapper;

    @Transactional(readOnly = true)
    public Page<CandidatoDTO> findAll(Pageable pageable) {
        return candidatoRepository.findAll(pageable)
                .map(candidatoMapper::toDto)
                ;
    }

    @Transactional(readOnly = true)
    public Optional<CandidatoDTO> findById(Long id) {
        return candidatoRepository.findById(id)
                .map(candidatoMapper::toDto);
    }


    @Transactional
    public CandidatoDTO create(CandidatoRequest request) {
        CandidatoRequest requestSanitizado = sanitizarRequest(request);
        validateCandidatoBusinessRules(requestSanitizado);
        Candidato candidato = candidatoMapper.toEntity(requestSanitizado);
        candidato = candidatoRepository.save(candidato);
        return candidatoMapper.toDto(candidato);
    }

    @Transactional
    public Optional<CandidatoDTO> update(Long id, CandidatoRequest request) {
        CandidatoRequest requestSanitizado = sanitizarRequest(request);
        validateCandidatoBusinessRules(requestSanitizado);
        return candidatoRepository.findById(id)
                .map(candidato -> {
                    candidatoMapper.updateEntityFromRequest(requestSanitizado, candidato);
                    Candidato updatedCandidato = candidatoRepository.save(candidato);
                    return candidatoMapper.toDto(updatedCandidato);
                });
    }

    @Transactional
    public void deleteById(Long id) {
        candidatoRepository.deleteById(id);
    }

    private void validateCandidatoBusinessRules(CandidatoRequest request) {
        // Validar que el email sea único
        if (candidatoRepository.existsByEmail(request.email())) {
            throw new CandidatoBusinessException(
                    "Ya existe un candidato con el mismo email"
            );
        }

        // Validar que la fuente sea una de las permitidas
        List<String> fuentesPermitidas = List.of(
                "LINKEDIN", "REFERIDO", "INDEED", "GLASSDOOR",
                "PORTAFOLIO", "EVENTO", "OTROS"
        );

        if (!fuentesPermitidas.contains(request.fuente().toUpperCase())) {
            throw new CandidatoBusinessException(
                    "Fuente no válida. Valores permitidos: " + String.join(", ", fuentesPermitidas)
            );
        }

        // Validar formato de nombre y apellido (solo letras y espacios)
        if (!request.nombre().matches("[a-zA-ZáéíóúÁÉÍÓÚñÑ\\s]+")) {
            throw new CandidatoBusinessException(
                    "El nombre solo puede contener letras y espacios"
            );
        }

        if (!request.apellido().matches("[a-zA-ZáéíóúÁÉÍÓÚñÑ\\s]+")) {
            throw new CandidatoBusinessException(
                    "El apellido solo puede contener letras y espacios"
            );
        }
    }
    private CandidatoRequest sanitizarRequest(CandidatoRequest request) {
        String nombreSanitizado = ValidationUtils.sanitizeXSS(request.nombre());
        String apellidoSanitizado = ValidationUtils.sanitizeXSS(request.apellido());
        String emailSanitizado = ValidationUtils.sanitizeXSS(request.email());
        String telefonoSanitizado = ValidationUtils.sanitizeXSS(request.telefono());
        String fuenteSanitizada = ValidationUtils.sanitizeXSS(request.fuente());
        return new CandidatoRequest(
                nombreSanitizado,
                apellidoSanitizado,
                emailSanitizado,
                telefonoSanitizado,
                fuenteSanitizada
        );
    }
}