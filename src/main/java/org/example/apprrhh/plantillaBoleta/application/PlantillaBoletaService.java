package org.example.apprrhh.plantillaBoleta.application;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;

import org.example.apprrhh.plantillaBoleta.application.dto.EstructuraBoleta;
import org.example.apprrhh.plantillaBoleta.application.dto.PlantillaBoletaDTO;
import org.example.apprrhh.plantillaBoleta.application.dto.PlantillaBoletaRequest;
import org.example.apprrhh.plantillaBoleta.application.mapper.PlantillaBoletaMapper;
import org.example.apprrhh.plantillaBoleta.domain.PlantillaBoleta;
import org.example.apprrhh.plantillaBoleta.domain.PlantillaBoletaRepository;
import org.example.apprrhh.plantillaBoleta.infrastructure.PlantillaBoletaException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import static org.example.apprrhh.shared.infrastructure.ValidationUtils.sanitizeXSS;

@Service
@RequiredArgsConstructor
public class PlantillaBoletaService {

    private final PlantillaBoletaRepository repository;
    private final PlantillaBoletaMapper mapper;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private static final String MSG_PLANTILLA_NO_ENCONTRADA = "Plantilla no encontrada";
    private static final String MSG_ESTRUCTURA_JSON_INVALIDA = "Estructura JSON inválida";
    private static final String MSG_JSON_ESTRUCTURA_INVALIDO = "JSON de estructura inválido";

    @Transactional
    public PlantillaBoletaDTO create(PlantillaBoletaRequest request) {
        PlantillaBoletaRequest safeRequest = sanitizeRequest(request);
        validarEstructuraJson(safeRequest.estructuraJson());
        PlantillaBoleta entity = mapper.toEntity(safeRequest);
        return mapper.toResponse(repository.save(entity));
    }

    @Transactional(readOnly = true)
    public Page<PlantillaBoletaDTO> findAll(Pageable pageable) {
        return repository.findAll(pageable).map(mapper::toResponse);
    }

    @Transactional(readOnly = true)
    public PlantillaBoletaDTO findById(Long id) {
        return repository.findById(id).map(mapper::toResponse)
                .orElseThrow(() -> new PlantillaBoletaException(MSG_PLANTILLA_NO_ENCONTRADA));
    }

    @Transactional
    public void delete(Long id) {
        repository.delete(id);
    }

    @Transactional
    public PlantillaBoletaDTO update(Long id, PlantillaBoletaRequest request) {
        PlantillaBoletaRequest safeRequest = sanitizeRequest(request);
        validarEstructuraJson(safeRequest.estructuraJson());
        PlantillaBoleta plantilla = repository.findById(id)
                .orElseThrow(() -> new PlantillaBoletaException(MSG_PLANTILLA_NO_ENCONTRADA));
        mapper.updateEntityFromRequest(safeRequest, plantilla);
        return mapper.toResponse(repository.save(plantilla));
    }

    @Transactional
    public EstructuraBoleta previsualizarPlantilla(Long id) {
        var plantilla = repository.findById(id)
                .orElseThrow(() -> new PlantillaBoletaException(MSG_PLANTILLA_NO_ENCONTRADA));

        try {
            return objectMapper.readValue(plantilla.getEstructuraJson(), EstructuraBoleta.class);
        } catch (Exception e) {
            throw new PlantillaBoletaException(MSG_ESTRUCTURA_JSON_INVALIDA);
        }
    }

    private void validarEstructuraJson(String json) {
        try {
            objectMapper.readTree(json);
        } catch (Exception e) {
            throw new PlantillaBoletaException(MSG_JSON_ESTRUCTURA_INVALIDO);
        }
    }

    private PlantillaBoletaRequest sanitizeRequest(PlantillaBoletaRequest request) {
        String safeNombre = sanitizeXSS(request.nombre());
        String safeDescripcion = request.descripcion() != null ? sanitizeXSS(request.descripcion()) : null;
        String safeEstructuraJson = sanitizeXSS(request.estructuraJson());
        return new PlantillaBoletaRequest(safeNombre, safeDescripcion, safeEstructuraJson);
    }
}