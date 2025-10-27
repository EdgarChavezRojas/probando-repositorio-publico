package org.example.apprrhh.beneficio.application;

import lombok.RequiredArgsConstructor;
import org.example.apprrhh.beneficio.application.dto.BeneficioDTO;
import org.example.apprrhh.beneficio.application.dto.BeneficioRequest;
import org.example.apprrhh.beneficio.application.mapper.BeneficioMapper;
import org.example.apprrhh.beneficio.domain.Beneficio;
import org.example.apprrhh.beneficio.domain.BeneficioRepository;
import org.example.apprrhh.beneficio.infrastructure.BeneficioBusinessException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class BeneficioService {
    private final BeneficioRepository beneficioRepository;
    private final BeneficioMapper beneficioMapper;

    private static final String XSS_REGEX = "<[^>]*>";

    @Transactional(readOnly = true)
    public List<BeneficioDTO> findAll(Pageable pageable) {
        return beneficioRepository.findAll(pageable
                )
                .stream()
                .map(beneficioMapper::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public Optional<BeneficioDTO> findById(Long id) {
        return beneficioRepository.findById(id)
                .map(beneficioMapper::toDto);
    }
    @Transactional
    public BeneficioDTO create(BeneficioRequest request) {
        validateBeneficioBusinessRules(request);
        // Sanitización directa de los campos para evitar XSS
        String nombreSanitizado = request.nombre() != null ? request.nombre().replaceAll(XSS_REGEX, "") : null;
        String descripcionSanitizada = request.descripcion() != null ? request.descripcion().replaceAll(XSS_REGEX, "") : null;
        String tipoSanitizado = request.tipo() != null ? request.tipo().replaceAll(XSS_REGEX, "") : null;
        BeneficioRequest requestSanitizado = new BeneficioRequest(
            nombreSanitizado,
            descripcionSanitizada,
            tipoSanitizado
        );
        Beneficio beneficio = beneficioMapper.toEntity(requestSanitizado);
        beneficio = beneficioRepository.save(beneficio);
        return beneficioMapper.toDto(beneficio);
    }
    @Transactional
    public Optional<BeneficioDTO> update(Long id, BeneficioRequest request) {
        validateBeneficioBusinessRules(request);
        return beneficioRepository.findById(id)
                .map(beneficio -> {
                    beneficioMapper.updateEntityFromRequest(request, beneficio);
                    Beneficio updatedBeneficio = beneficioRepository.save(beneficio);
                    return beneficioMapper.toDto(updatedBeneficio);
                });
    }
    @Transactional
    public void deleteById(Long id) {
        beneficioRepository.deleteById(id);
    }
    @Transactional(readOnly = true)
    public Page<BeneficioDTO> searchByNombre(String q, Pageable pageable){ return beneficioRepository.searchByNombre(q, pageable).map(
            beneficioMapper::toDto
    ); }
    @Transactional(readOnly = true)
    public Page<BeneficioDTO> searchByTipo(String tipo, Pageable pageable){ return beneficioRepository.searchByTipo(tipo, pageable).map(
            beneficioMapper::toDto
    ); }
    private void validateBeneficioBusinessRules(BeneficioRequest request) {
        List<String> tiposPermitidos = List.of("SALUD", "COMEDOR", "TRANSPORTE", "EDUCACION", "OTROS");
        String tipo = request.tipo() != null ? request.tipo().toUpperCase() : "";
        if (!tiposPermitidos.contains(tipo)) {
            throw new BeneficioBusinessException(
                    "Tipo de beneficio no válido. Valores permitidos: %s".formatted(tiposPermitidos)
            );
        }
        if (beneficioRepository.existsByNombreIgnoreCase(request.nombre())) {
            throw new BeneficioBusinessException(
                    "Ya existe un beneficio con el mismo nombre"
            );
        }
        if (contienePalabrasProhibidas(request.descripcion())) {
            throw new BeneficioBusinessException(
                    "La descripción contiene términos no permitidos"
            );
        }
    }

    private boolean contienePalabrasProhibidas(String descripcion) {
        if (descripcion == null) return false;
        List<String> palabrasProhibidas = List.of("provisional", "temporal", "sin garantía");
        return palabrasProhibidas.stream()
                .anyMatch(palabra -> descripcion.toLowerCase().contains(palabra.toLowerCase()));
    }

}