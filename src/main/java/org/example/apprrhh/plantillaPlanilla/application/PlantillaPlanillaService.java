package org.example.apprrhh.plantillaPlanilla.application;


import lombok.RequiredArgsConstructor;
import org.example.apprrhh.plantillaPlanilla.application.dto.PlantillaPlanillaDTO;
import org.example.apprrhh.plantillaPlanilla.application.dto.PlantillaPlanillaRequest;
import org.example.apprrhh.plantillaPlanilla.application.mapper.PlantillaPlanillaMapper;
import org.example.apprrhh.plantillaPlanilla.domain.PlantillaPlanilla;
import org.example.apprrhh.plantillaPlanilla.domain.PlantillaPlanillaRepository;
import org.example.apprrhh.plantillaPlanilla.infrastructure.PlantillaPlanillaException;
import org.example.apprrhh.shared.infrastructure.ValidationUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;



@Service
@RequiredArgsConstructor
public class PlantillaPlanillaService {
    private final PlantillaPlanillaRepository repository;
    private final PlantillaPlanillaMapper mapper;

    private static final String MSG_PLANTILLA_NO_ENCONTRADA = "Plantilla no encontrada";

    private PlantillaPlanillaRequest sanitizeRequest(PlantillaPlanillaRequest request) {
        String safeNombre = ValidationUtils.sanitizeXSS(request.nombre());
        String safeDescripcion = request.descripcion() != null ? ValidationUtils.sanitizeXSS(request.descripcion()) : null;
        // NO sanitizar estructuraJson con XSS porque es JSON y necesita mantener su estructura
        // Solo validar que sea JSON válido (se hace en validarEstructuraJson)
        String safeEstructuraJson = request.estructuraJson() != null ? request.estructuraJson().trim() : "{}";
        return new PlantillaPlanillaRequest(safeNombre, safeDescripcion, safeEstructuraJson);
    }

    @Transactional
    public PlantillaPlanillaDTO create(PlantillaPlanillaRequest request) {
        PlantillaPlanillaRequest safeRequest = sanitizeRequest(request);
        validarEstructuraJson(safeRequest.estructuraJson());
        PlantillaPlanilla entity = mapper.toEntity(safeRequest);
        PlantillaPlanilla saved = repository.save(entity);
        return mapper.toResponse(saved);
    }

    @Transactional
    public PlantillaPlanillaDTO update(Long id, PlantillaPlanillaRequest request) {
        PlantillaPlanillaRequest safeRequest = sanitizeRequest(request);
        PlantillaPlanilla entity = repository.findById(id)
                .orElseThrow(() -> new PlantillaPlanillaException(MSG_PLANTILLA_NO_ENCONTRADA));

        entity.setNombre(safeRequest.nombre());
        entity.setDescripcion(safeRequest.descripcion());
        entity.setEstructuraJson(safeRequest.estructuraJson());

        validarEstructuraJson(entity.getEstructuraJson());
        PlantillaPlanilla updated = repository.save(entity);
        return mapper.toResponse(updated);
    }

    @Transactional(readOnly = true)
    public PlantillaPlanillaDTO findById(Long id) {
        return repository.findById(id)
                .map(mapper::toResponse)
                .orElseThrow(() -> new PlantillaPlanillaException(MSG_PLANTILLA_NO_ENCONTRADA));
    }

    @Transactional(readOnly = true)
    public Page<PlantillaPlanillaDTO> findAll(Pageable pageable) {
        return repository.findAll(pageable)
                .map(mapper::toResponse)
                ;
    }

    @Transactional
    public void delete(Long id) {
        PlantillaPlanilla entity = repository.findById(id)
                .orElseThrow(() -> new PlantillaPlanillaException(MSG_PLANTILLA_NO_ENCONTRADA));
        repository.delete(entity);
    }

    @Transactional
    public PlantillaPlanillaDTO clonar(Long id) {
        PlantillaPlanilla original = repository.findById(id)
                .orElseThrow(() -> new PlantillaPlanillaException(MSG_PLANTILLA_NO_ENCONTRADA));

        PlantillaPlanilla clon = new PlantillaPlanilla();
        clon.setNombre(original.getNombre() + " (Clon)");
        clon.setDescripcion(original.getDescripcion());
        clon.setEstructuraJson(original.getEstructuraJson());

        PlantillaPlanilla saved = repository.save(clon);
        return mapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public String previsualizar(Long id) {
        PlantillaPlanilla entity = repository.findById(id)
                .orElseThrow(() -> new PlantillaPlanillaException(MSG_PLANTILLA_NO_ENCONTRADA));
        return entity.getEstructuraJson();
    }

    private void validarEstructuraJson(String estructuraJson) {
        ValidationUtils.validarJson(estructuraJson, "estructuraJson");
    }
}
