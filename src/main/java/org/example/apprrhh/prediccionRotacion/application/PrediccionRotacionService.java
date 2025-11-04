package org.example.apprrhh.prediccionRotacion.application;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.example.apprrhh.empleado.domain.Empleado;
import org.example.apprrhh.empleado.domain.EmpleadoRepository;
import org.example.apprrhh.modeloIA.domain.ModeloIA;
import org.example.apprrhh.modeloIA.domain.ModeloIARepository;
import org.example.apprrhh.prediccionRotacion.application.dto.PrediccionRotacionDTO;
import org.example.apprrhh.prediccionRotacion.application.dto.PrediccionRotacionRequest;
import org.example.apprrhh.prediccionRotacion.application.mapper.PrediccionRotacionMapper;
import org.example.apprrhh.prediccionRotacion.domain.PrediccionRotacion;
import org.example.apprrhh.prediccionRotacion.domain.PrediccionRotacionRepository;
import org.example.apprrhh.prediccionRotacion.infrastructure.PrediccionRotacionException;
import org.example.apprrhh.shared.infrastructure.ValidationUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
@Transactional
public class PrediccionRotacionService {

    private final PrediccionRotacionRepository repository;
    private final PrediccionRotacionMapper mapper;
    private final EmpleadoRepository empleadoRepository;
    private final ModeloIARepository modeloIARepository;
    private final ObjectMapper objectMapper;

    private static final String ERR_PREDICCION_NO_ENCONTRADA = "Predicción no encontrada: %d";
    private static final String ERR_EMPLEADO_NO_EXISTE = "Empleado no existe: %d";
    private static final String ERR_MODELO_NO_EXISTE = "Modelo IA no existe: %d";
    private static final String ERR_EXPLICABILIDAD_INVALIDA = "Explicabilidad inválida: %s";

    @Transactional
    public PrediccionRotacionDTO crear(PrediccionRotacionRequest request) {
        validarRequest(request);

        Empleado empleado = empleadoRepository.findById(request.idEmpleado())
                .orElseThrow(() -> new PrediccionRotacionException("Empleado no encontrado"));

        ModeloIA modelo = modeloIARepository.findById(request.idModelo())
                .orElseThrow(() -> new PrediccionRotacionException("Modelo IA no encontrado"));

        PrediccionRotacion entity = mapper.toEntity(request);
        entity.setEmpleado(empleado);
        entity.setModeloIA(modelo);

        return mapper.toDTO(repository.save(entity));
    }

    @Transactional(readOnly = true)
    public Page<PrediccionRotacionDTO> listarPorEmpleado(Long idEmpleado, Pageable pageable) {
        return repository.findByEmpleado(idEmpleado, pageable)
                .map(mapper::toDTO);
    }

    @Transactional(readOnly = true)
    public Page<PrediccionRotacionDTO> listarPorModelo(Long idModelo, Pageable pageable) {
        return repository.findByModeloIaIdModelo(idModelo, pageable)
                .map(mapper::toDTO);
    }

    @Transactional(readOnly = true)
    public Double promedioPorModelo(Long idModelo) {
        return repository.promedioProbabilidadPorModelo(idModelo);
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> consolidadoRiesgoPorEmpleado() {
        return repository.consolidadoRiesgoPorEmpleado().stream()
                .map(obj -> Map.of(
                        "idEmpleado", obj[0],
                        "nombre", obj[1],
                        "riesgoPromedio", obj[2]
                ))
                .toList();
    }

    @Transactional(readOnly = true)
    public Page<PrediccionRotacionDTO> empleadosEnRiesgo(Double umbral, Pageable pageable) {
        return repository.findEmpleadosEnRiesgo(umbral, pageable).map(mapper::toDTO);
    }
    @Transactional(readOnly = true)
    public List<Map<String, Object>> distribucionPorModelo() {
        List<Object[]> resultados = repository.obtenerDistribucionPorModelo();
        List<Map<String, Object>> salida = new ArrayList<>();
        for (Object[] r : resultados) {
            Map<String, Object> fila = new HashMap<>();
            fila.put("idModelo", r[0]);
            fila.put("promedio", r[1]);
            fila.put("max", r[2]);
            fila.put("min", r[3]);
            salida.add(fila);
        }
        return salida;
    }
    @Transactional(readOnly = true)
    public Map<String, Double> obtenerExplicabilidad(Long idPrediccion) {
        var pred = repository.findById(idPrediccion)
                .orElseThrow(() -> new PrediccionRotacionException(String.format(ERR_PREDICCION_NO_ENCONTRADA, idPrediccion)));

        String json = pred.getExplicabilidadJson();
        if (json == null || json.isBlank()) {
            return Map.of();
        }

        try {
            return objectMapper.readValue(json, new TypeReference<>() {
            });
        } catch (Exception e) {
            throw new PrediccionRotacionException(String.format(ERR_EXPLICABILIDAD_INVALIDA, e.getMessage()));
        }
    }
    @Transactional(readOnly = true)
    public Page<PrediccionRotacionDTO> buscarPorRangoFechas(Long idEmpleado,LocalDateTime desde, LocalDateTime hasta, Pageable pageable) {
        return repository.findByFechaPredBetween(idEmpleado,desde, hasta, pageable)
                .map(mapper::toDTO);
    }

    @Transactional
    public PrediccionRotacionDTO actualizar(Long id, PrediccionRotacionRequest request) {
        validarRequest(request);

        PrediccionRotacion existente = repository.findById(id)
                .orElseThrow(() -> new PrediccionRotacionException(String.format(ERR_PREDICCION_NO_ENCONTRADA, id)));

        // Relaciones (cargar sólo si cambian)
        if (!existente.getEmpleado().getIdEmpleado().equals(request.idEmpleado())) {
            var empleado = empleadoRepository.findById(request.idEmpleado())
                    .orElseThrow(() -> new PrediccionRotacionException(String.format(ERR_EMPLEADO_NO_EXISTE, request.idEmpleado())));
            existente.setEmpleado(empleado);
        }
        if (!existente.getModeloIA().getIdModelo().equals(request.idModelo())) {
            var modelo = modeloIARepository.findById(request.idModelo())
                    .orElseThrow(() -> new PrediccionRotacionException(String.format(ERR_MODELO_NO_EXISTE, request.idModelo())));
            existente.setModeloIA(modelo);
        }

        existente.setProbabilidad(request.probabilidad());
        existente.setFechaPred(request.fechaPred());

        // Normalizar explicabilidad a JSON tipado
        existente.setExplicabilidadJson(aJsonSeguro(request.explicabilidadJson()));

        return mapper.toDTO(repository.save(existente));
    }

    @Transactional
    public void eliminar(Long id) {
        if (!repository.existsById(id)) {
            throw new PrediccionRotacionException(String.format(ERR_PREDICCION_NO_ENCONTRADA, id));
        }
        repository.deleteById(id);
    }
    private void validarRequest(PrediccionRotacionRequest request) {
        ValidationUtils.validarRango(request.probabilidad(), 0.0, 1.0, "probabilidad");
        ValidationUtils.validarId(request.idEmpleado(), "idEmpleado");
        ValidationUtils.validarId(request.idModelo(), "idModelo");
        if (!empleadoRepository.existsById(request.idEmpleado())) {
            throw new PrediccionRotacionException("El empleado no existe");
        }
        var modelo = modeloIARepository.findById(request.idModelo())
                .orElseThrow(() -> new PrediccionRotacionException("El modelo IA no existe"));
        if (modelo.getFechaEntrenamiento() == null) {
            throw new PrediccionRotacionException("El modelo IA no está entrenado");
        }
        boolean existeMismaFecha = repository.findByEmpleado(
                        request.idEmpleado(), Pageable.unpaged())
                .stream()
                .anyMatch(p -> p.getFechaPred().toLocalDate().equals(request.fechaPred().toLocalDate())
                        && Objects.equals(p.getModeloIA().getIdModelo(), request.idModelo()));
        if (existeMismaFecha) {
            throw new PrediccionRotacionException("Ya existe una predicción para este empleado, modelo y fecha");
        }

    }
    private String aJsonSeguro(@NotBlank String explicabilidad) {
        try {
            if (explicabilidad == null || explicabilidad.isEmpty()) return null;
            return objectMapper.writeValueAsString(explicabilidad);
        } catch (Exception e) {
            throw new PrediccionRotacionException(String.format(ERR_EXPLICABILIDAD_INVALIDA, e.getMessage()));
        }
    }
}