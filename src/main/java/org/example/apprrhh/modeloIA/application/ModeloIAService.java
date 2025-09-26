package org.example.apprrhh.modeloIA.application;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.example.apprrhh.modeloIA.application.dto.ModeloIAEstadisticasDTO;
import org.example.apprrhh.modeloIA.application.dto.ModeloIARequest;
import org.example.apprrhh.modeloIA.application.dto.ModeloIADTO;
import org.example.apprrhh.modeloIA.application.mapper.ModeloIAMapper;
import org.example.apprrhh.modeloIA.domain.ModeloIA;
import org.example.apprrhh.modeloIA.domain.ModeloIARepository;
import org.example.apprrhh.modeloIA.domain.TipoModelo;
import org.example.apprrhh.modeloIA.infrastructure.ModeloIAException;
import org.example.apprrhh.shared.infrastructure.ValidationUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ModeloIAService {

    private final ModeloIARepository repository;
    private final ModeloIAMapper mapper;
    private final ObjectMapper objectMapper;
    @Transactional
    public ModeloIADTO crear(ModeloIARequest request) {
        ModeloIARequest safeRequest = sanitizeRequest(request);
        validarRequest(safeRequest, null);
        try {
            ModeloIA entity = mapper.toEntity(safeRequest);
            entity.setMetricasJson(objectMapper.writeValueAsString(safeRequest.metricas()));
            return mapper.toDTO(repository.save(entity));
        } catch (JsonProcessingException e) {
            throw new ModeloIAException("Error serializando métricas: " + e.getMessage());
        }
    }

    // 🔹 Actualizar modelo
    @Transactional
    public ModeloIADTO actualizar(Long id, ModeloIARequest request) {
        ModeloIARequest safeRequest = sanitizeRequest(request);
        validarRequest(safeRequest, id);
        ModeloIA existente = repository.findById(id)
                .orElseThrow(() -> new ModeloIAException("No existe modelo con ID " + id));
        try {
            mapper.updateFromRequest(safeRequest, existente);
            existente.setMetricasJson(objectMapper.writeValueAsString(safeRequest.metricas()));
            return mapper.toDTO(repository.save(existente));
        } catch (JsonProcessingException e) {
            throw new ModeloIAException("Error serializando métricas: " + e.getMessage());
        }
    }

    // 🔹 Buscar por ID
    @Transactional(readOnly = true)
    public ModeloIADTO buscarPorId(Long id) {
        ModeloIA entity = repository.findById(id)
                .orElseThrow(() -> new ModeloIAException("No existe modelo con ID " + id));
        return parsearMetricas(entity);
    }

    // 🔹 Listar todos con paginación
    @Transactional(readOnly = true)
    public Page<ModeloIADTO> listar(Pageable pageable) {
        return repository.findAll(pageable).map(this::parsearMetricas);
    }

    // 🔹 Eliminar
    @Transactional
    public void eliminar(Long id) {
        if (!repository.existsById(id)) {
            throw new ModeloIAException("No existe modelo con ID " + id);
        }
        repository.deleteById(id);
    }

    // 🔹 Buscar por tipo
    @Transactional(readOnly = true)
    public Page<ModeloIADTO> buscarPorTipo(TipoModelo tipo, Pageable pageable) {
        return repository.findByTipo(tipo, pageable).map(this::parsearMetricas);
    }
    @Transactional(readOnly = true)
    public List<ModeloIADTO> obtenerVersionesPorNombre(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            throw new ModeloIAException("El nombre no puede estar vacío");
        }
        return repository.findVersionesByNombre(nombre).stream().map(this::parsearMetricas).toList();
    }

    // 🔹 Listar modelos más recientes (según fecha de entrenamiento)
    @Transactional
    public Page<ModeloIADTO> listarRecientes(Pageable pageable) {
        return repository.findRecientes(pageable).map(this::parsearMetricas);
    }

    @Transactional(readOnly = true)
    public List<ModeloIAEstadisticasDTO> obtenerEstadisticas() {
        List<Object[]> resultados = repository.obtenerEstadisticasGlobales();
        return resultados.stream()
                .map(r -> new ModeloIAEstadisticasDTO(
                        (TipoModelo) r[0],
                        (Long) r[1],
                        (Double) r[2],
                        (Double) r[3]
                ))
                .toList();
    }

    @Transactional
    public ModeloIADTO rollbackVersion(String nombre, String version) {
        ModeloIA versionAnterior = repository.findByNombreAndVersion(nombre, version)
                .orElseThrow(() -> new ModeloIAException("No existe la versión " + version + " para el modelo " + nombre));

        ModeloIA rollback = new ModeloIA();
        rollback.setNombre(versionAnterior.getNombre());
        rollback.setVersion(versionAnterior.getVersion() + "-rollback"); // Nueva etiqueta
        rollback.setTipo(versionAnterior.getTipo());
        rollback.setFechaEntrenamiento(LocalDateTime.now());
        rollback.setMetricasJson(versionAnterior.getMetricasJson());

        return mapper.toDTO(repository.save(rollback));
    }

    private void validarRequest(ModeloIARequest request, Long idOpcional)  {
        if (request == null) {
            throw new ModeloIAException("El request no puede ser nulo");
        }
        try {
            ValidationUtils.notBlank(request.nombre(), "El nombre del modelo es obligatorio");
            ValidationUtils.notBlank(request.version(), "La versión del modelo es obligatoria");
            ValidationUtils.notNull(request.tipo(), "El tipo de modelo es obligatorio");
            ValidationUtils.notNull(request.fechaEntrenamiento(), "La fecha de entrenamiento no puede ser nula");
        } catch (IllegalArgumentException e) {
            throw new ModeloIAException(e.getMessage());
        }

        boolean existe = repository.existsByNombreAndVersion(request.nombre(), request.version());
        if (existe && (idOpcional == null || !repository.findById(idOpcional)
                .map(m -> m.getNombre().equals(request.nombre()) && m.getVersion().equals(request.version()))
                .orElse(false))) {
            throw new ModeloIAException("Ya existe un modelo con nombre "
                    + request.nombre() + " y versión " + request.version());
        }
    }
    // 🔹 Parsear métricas JSON → Map en DTO
    private ModeloIADTO parsearMetricas(ModeloIA entity) {
        try {
            Map<String, Object> metricas = objectMapper.readValue(
                    entity.getMetricasJson(),
                    new TypeReference<>() {
                    }
            );
            return new ModeloIADTO(
                    entity.getIdModelo(),
                    entity.getNombre(),
                    entity.getVersion(),
                    entity.getTipo(),
                    entity.getFechaEntrenamiento(),
                    metricas
            );
        } catch (Exception e) {
            throw new ModeloIAException("Error parseando métricas: " + e.getMessage());
        }
    }
    private ModeloIARequest sanitizeRequest(ModeloIARequest request) {
        String nombre = ValidationUtils.sanitizeXSS(request.nombre());
        String version = ValidationUtils.sanitizeXSS(request.version());
        String tipo = request.tipo() != null ? ValidationUtils.sanitizeXSS(request.tipo()) : null;
        // Los demás campos se pasan tal cual
        return new ModeloIARequest(
                nombre,
                version,
                tipo,
                request.fechaEntrenamiento(),
                request.metricas()
        );
    }
}