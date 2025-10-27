package org.example.apprrhh.flujoAprobacion.application;

import lombok.RequiredArgsConstructor;
import org.example.apprrhh.flujoAprobacion.application.dto.FlujoAprobacionDTO;
import org.example.apprrhh.flujoAprobacion.application.dto.FlujoAprobacionRequest;
import org.example.apprrhh.flujoAprobacion.application.mapper.FlujoAprobacionMapper;
import org.example.apprrhh.flujoAprobacion.domain.FlujoAprobacion;
import org.example.apprrhh.flujoAprobacion.domain.FlujoAprobacionRepository;
import org.example.apprrhh.flujoAprobacion.infrastructure.FlujoAprobacionException;
import org.example.apprrhh.shared.infrastructure.ValidationUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;



@Service
@RequiredArgsConstructor
public class FlujoAprobacionService {

    private final FlujoAprobacionRepository repository;
    private final FlujoAprobacionMapper mapper;
    private static final String MSG_FLUJO_NO_ENCONTRADO = "Flujo no encontrado";

    @Transactional
    public FlujoAprobacionDTO create(FlujoAprobacionRequest req) {
        FlujoAprobacionRequest safeReq = sanitizeRequest(req);
        validarFlujo(safeReq);
        FlujoAprobacion flujo = mapper.toEntity(safeReq);
        return mapper.toResponse(repository.save(flujo));
    }

    @Transactional(readOnly = true)
    public Page<FlujoAprobacionDTO> listar(Pageable pageable) {
        return repository.findAll(pageable).map(mapper::toResponse);
    }

    @Transactional
    public void delete(Long id) {
        repository.deleteById(id);
    }

    @Transactional
    public FlujoAprobacionDTO cambiarEstado(Long id, boolean activo) {
        FlujoAprobacion flujo = repository.findById(id)
                .orElseThrow(() -> new FlujoAprobacionException(MSG_FLUJO_NO_ENCONTRADO));
        flujo.setActivo(activo);
        return mapper.toResponse(repository.save(flujo));
    }

    @Transactional(readOnly = true)
    public FlujoAprobacionDTO obtenerPorId(Long id) {
        FlujoAprobacion flujo = repository.findById(id)
                .orElseThrow(() -> new FlujoAprobacionException(MSG_FLUJO_NO_ENCONTRADO));
        return mapper.toResponse(flujo);
    }

    @Transactional
    public FlujoAprobacionDTO actualizar(Long id, FlujoAprobacionRequest req) {
        FlujoAprobacion flujo = repository.findById(id)
                .orElseThrow(() -> new FlujoAprobacionException(MSG_FLUJO_NO_ENCONTRADO));
        FlujoAprobacionRequest safeReq = sanitizeRequest(req);
        validarFlujo(safeReq);
        flujo.setNombre(safeReq.nombre());
        flujo.setDescripcion(safeReq.descripcion());
        flujo.setActivo(safeReq.activo());
        return mapper.toResponse(repository.save(flujo));
    }

    private void validarFlujo(FlujoAprobacionRequest req) {
        try {
            ValidationUtils.notBlank(req.nombre(), "El nombre del flujo es obligatorio");
            ValidationUtils.notNull(req.activo(), "Debe indicar si el flujo está activo");
        } catch (IllegalArgumentException e) {
            throw new FlujoAprobacionException(e.getMessage());
        }
    }
    private FlujoAprobacionRequest sanitizeRequest(FlujoAprobacionRequest req) {
        String safeNombre = ValidationUtils.sanitizeXSS(req.nombre());
        String safeDescripcion = req.descripcion() != null ? ValidationUtils.sanitizeXSS(req.descripcion()) : null;
        return new FlujoAprobacionRequest(safeNombre, safeDescripcion, req.activo());
    }
}