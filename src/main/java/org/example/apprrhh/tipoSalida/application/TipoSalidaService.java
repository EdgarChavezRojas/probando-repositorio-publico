package org.example.apprrhh.tipoSalida.application;

import lombok.RequiredArgsConstructor;
import org.example.apprrhh.tipoSalida.application.dto.TipoSalidaDTO;
import org.example.apprrhh.tipoSalida.application.dto.TipoSalidaRequest;
import org.example.apprrhh.tipoSalida.application.mapper.TipoSalidaMapper;
import org.example.apprrhh.tipoSalida.domain.TipoSalidaRepository;
import org.example.apprrhh.tipoSalida.infrastructure.TipoSalidaException;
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
        validarNombre(req.nombre());
        return mapper.toResponse(repo.save(mapper.toEntity(req)));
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
        var entity = repo.findById(id)
                .orElseThrow(() -> new TipoSalidaException("Tipo de salida no encontrado"));
        entity.setNombre(req.nombre());
        entity.setDescripcion(req.descripcion());
        entity.setGoceHaberes(req.goceHaberes());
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

    // 🔹 Validaciones de negocio
    private void validarNombre(String nombre) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new TipoSalidaException("El nombre del tipo de salida es obligatorio");
        }
    }
}