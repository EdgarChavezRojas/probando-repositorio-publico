package org.example.apprrhh.feature.application;

import lombok.RequiredArgsConstructor;
import org.example.apprrhh.feature.application.dto.FeatureDTO;
import org.example.apprrhh.feature.application.dto.FeatureRequest;
import org.example.apprrhh.feature.application.mapper.FeatureMapper;
import org.example.apprrhh.feature.domain.Feature;
import org.example.apprrhh.feature.domain.FeatureRepository;
import org.example.apprrhh.feature.infrastructure.FeatureException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.example.apprrhh.shared.infrastructure.ValidationUtils.sanitizeXSS;

@Service
@RequiredArgsConstructor
public class FeatureService {

    private final FeatureRepository repository;
    private final FeatureMapper mapper;

    @Transactional
    public FeatureDTO create(FeatureRequest request) {
        // Sanitizar campos sensibles
        String safeNombre = sanitizeXSS(request.nombre());
        String safeDescripcion = request.descripcion() != null ? sanitizeXSS(request.descripcion()) : null;
        FeatureRequest safeRequest = new FeatureRequest(safeNombre, safeDescripcion);
        validarNombreUnico(safeRequest.nombre());
        Feature feature = mapper.toEntity(safeRequest);
        return mapper.toDto(repository.save(feature));
    }

    @Transactional(readOnly = true)
    public FeatureDTO findById(Long id) {
        return repository.findById(id)
                .map(mapper::toDto)
                .orElseThrow(() -> new FeatureException("Feature no encontrada"));
    }

    @Transactional(readOnly = true)
    public Page<FeatureDTO> findAll(Pageable pageable) {
        return repository.findAll(pageable)
                .map(mapper::toDto)
                ;
    }

    @Transactional
    public FeatureDTO update(Long id, FeatureRequest request) {
        var feature = repository.findById(id)
                .orElseThrow(() -> new FeatureException("Feature no encontrada"));
        String safeNombre = sanitizeXSS(request.nombre());
        String safeDescripcion = request.descripcion() != null ? sanitizeXSS(request.descripcion()) : null;
        if (!feature.getNombre().equals(safeNombre)) {
            validarNombreUnico(safeNombre);
        }
        feature.setNombre(safeNombre);
        feature.setDescripcion(safeDescripcion);
        return mapper.toDto(repository.save(feature));
    }

    @Transactional
    public void delete(Long id) {
        if (repository.findById(id).isEmpty()) {
            throw new FeatureException("Feature no encontrada");
        }
        repository.deleteById(id);
    }


    private void validarNombreUnico(String nombre) {
        if (repository.existsByNombre(nombre)) {
            throw new FeatureException("Ya existe una feature con ese nombre");
        }
    }
}