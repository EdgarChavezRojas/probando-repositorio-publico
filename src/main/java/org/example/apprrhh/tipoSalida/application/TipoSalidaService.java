package org.example.apprrhh.tipoSalida.application;

import lombok.RequiredArgsConstructor;
import org.example.apprrhh.tipoSalida.application.dto.TipoSalidaDTO;
import org.example.apprrhh.tipoSalida.application.dto.TipoSalidaRequest;
import org.example.apprrhh.tipoSalida.application.mapper.TipoSalidaMapper;
import org.example.apprrhh.tipoSalida.domain.TipoSalidaRepository;
import org.example.apprrhh.tipoSalida.infrastructure.TipoSalidaException;
import org.example.apprrhh.shared.infrastructure.ValidationUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class TipoSalidaService {

    private final TipoSalidaRepository repo;
    private final TipoSalidaMapper mapper;


    @Transactional
    public TipoSalidaDTO create(TipoSalidaRequest req) {
        TipoSalidaRequest safeReq = sanitizeRequest(req);
        validarNombre(safeReq.nombre());
        return mapper.toResponse(repo.save(mapper.toEntity(safeReq)));
    }

    @Transactional(readOnly = true)
    public TipoSalidaDTO findById(Long id) {
        return repo.findById(id)
                .map(mapper::toResponse)
                .orElseThrow(() -> new TipoSalidaException("Tipo de salida no encontrado"));
    }

    @Transactional(readOnly = true)
    public Page<TipoSalidaDTO> findAll(Pageable pageable) {
        return repo.findAll(pageable).map(mapper::toResponse);
    }

    @Transactional
    public TipoSalidaDTO update(Long id, TipoSalidaRequest req) {
        TipoSalidaRequest safeReq = sanitizeRequest(req);
        var entity = repo.findById(id)
                .orElseThrow(() -> new TipoSalidaException("Tipo de salida no encontrado"));
        entity.setNombre(safeReq.nombre());
        entity.setDescripcion(safeReq.descripcion());
        entity.setGoceHaberes(safeReq.goceHaberes());
        validarNombre(entity.getNombre());
        return mapper.toResponse(repo.save(entity));
    }

    @Transactional
    public void delete(Long id) {
        if (repo.findById(id).isEmpty()) {
            throw new TipoSalidaException("Tipo de salida no encontrado");
        }
        repo.deleteById(id);
    }


    private void validarNombre(String nombre) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new TipoSalidaException("El nombre del tipo de salida es obligatorio");
        }
    }
    private TipoSalidaRequest sanitizeRequest(TipoSalidaRequest req) {
        String nombre = ValidationUtils.sanitizeXSS(req.nombre());
        String descripcion = ValidationUtils.sanitizeXSS(req.descripcion());
        Boolean goceHaberes = req.goceHaberes();
        return new TipoSalidaRequest(nombre, descripcion, goceHaberes);
    }

}