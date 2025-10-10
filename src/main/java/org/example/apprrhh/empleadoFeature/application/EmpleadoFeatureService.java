package org.example.apprrhh.empleadoFeature.application;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.example.apprrhh.empleadoFeature.application.dto.EmpleadoFeatureDTO;
import org.example.apprrhh.empleadoFeature.application.dto.EmpleadoFeatureRequest;
import org.example.apprrhh.empleadoFeature.application.mapper.EmpleadoFeatureMapper;
import org.example.apprrhh.empleadoFeature.domain.EmpleadoFeature;
import org.example.apprrhh.empleadoFeature.domain.EmpleadoFeatureId;
import org.example.apprrhh.empleadoFeature.domain.EmpleadoFeatureRepository;
import org.example.apprrhh.empleadoFeature.infrastructure.EmpleadoFeatureException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class EmpleadoFeatureService {

    private final EmpleadoFeatureRepository repository;
    private final EmpleadoFeatureMapper mapper;
    private final ObjectMapper objectMapper;


    @Transactional
    public EmpleadoFeatureDTO crear(EmpleadoFeatureRequest request) {
        validarRequest(request);
        EmpleadoFeature entity = mapper.toEntity(request);
        return mapper.toDTO(repository.save(entity));
    }
    @Transactional(readOnly = true)
    public EmpleadoFeatureDTO obtener(Long idEmpleado, Long idFeature) {
        return mapper.toDTO(repository.findById(new EmpleadoFeatureId(idEmpleado, idFeature))
                .orElseThrow(() -> new EmpleadoFeatureException("Feature no encontrada")));
    }
    @Transactional(readOnly = true)
    public Page<EmpleadoFeatureDTO> listar(Pageable pageable) {
        return repository.findAll(pageable).map(mapper::toDTO);
    }
    @Transactional
    public void eliminar(Long idEmpleado, Long idFeature) {
        repository.deleteById(new EmpleadoFeatureId(idEmpleado, idFeature));
    }
    @Transactional(readOnly = true)
    public Optional<EmpleadoFeatureDTO> obtenerUltimoValor(Long idEmpleado, Long idFeature) {
        return repository.findTopById_IdEmpleadoAndId_IdFeatureOrderByTsDesc(idEmpleado, idFeature).map(mapper::toDTO);
    }
    @Transactional(readOnly = true)
    public Page<EmpleadoFeatureDTO> filtrarPorEmpleadoYFechas(Long idEmpleado, LocalDateTime desde, LocalDateTime hasta, Pageable pageable) {
        return repository.findById_IdEmpleadoAndTsBetween(idEmpleado, desde, hasta, pageable).map(mapper::toDTO);
    }
    @Transactional(readOnly = true)
    public Page<EmpleadoFeatureDTO> listarPorEmpleado(Long idEmpleado, Pageable pageable) {
        if (idEmpleado == null || idEmpleado <= 0) {
            throw new EmpleadoFeatureException("El idEmpleado debe ser válido");
        }
        return repository.findById_IdEmpleado(idEmpleado, pageable).map(mapper::toDTO);
    }

    @Transactional(readOnly = true)
    public Page<EmpleadoFeatureDTO> listarPorFeature(Long idFeature, Pageable pageable) {
        if (idFeature == null || idFeature <= 0) {
            throw new EmpleadoFeatureException("El idFeature debe ser válido");
        }
        return repository.findById_IdFeature(idFeature, pageable).map(mapper::toDTO);
    }
    @Transactional
    public EmpleadoFeatureDTO actualizar(Long idEmpleado, Long idFeature, EmpleadoFeatureRequest request) {
        validarRequest(request);
        EmpleadoFeatureId id = new EmpleadoFeatureId(idEmpleado, idFeature);
        repository.findById(id)
                .orElseThrow(() -> new EmpleadoFeatureException("Feature no encontrada"));
        EmpleadoFeature actualizado = mapper.toEntity(request);
        actualizado.setIdEmpleadoFeature(id);
        actualizado = repository.save(actualizado);
        return mapper.toDTO(actualizado);
    }
    private void validarRequest(EmpleadoFeatureRequest request) {
        if (request.ts().isAfter(LocalDateTime.now())) {
            throw new EmpleadoFeatureException("El timestamp no puede estar en el futuro");
        }
        try {
            objectMapper.readTree(request.valorJson());
        } catch (Exception e) {
            throw new EmpleadoFeatureException("El valor JSON no es válido: " + e.getMessage());
        }
    }
}