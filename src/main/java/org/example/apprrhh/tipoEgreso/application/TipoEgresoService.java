package org.example.apprrhh.tipoEgreso.application;

import lombok.RequiredArgsConstructor;
import org.example.apprrhh.tipoEgreso.application.dto.TipoEgresoDTO;
import org.example.apprrhh.tipoEgreso.application.dto.TipoEgresoRequest;
import org.example.apprrhh.tipoEgreso.application.mapper.TipoEgresoMapper;
import org.example.apprrhh.tipoEgreso.domain.TipoEgresoRepository;
import org.example.apprrhh.tipoEgreso.infrastructure.TipoEgresoException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class TipoEgresoService {

    private final TipoEgresoRepository repo;
    private final TipoEgresoMapper mapper;

    @Transactional
    public TipoEgresoDTO create(TipoEgresoRequest req) {
        validarNombre(req.nombre());
        return mapper.toResponse(repo.save(mapper.toEntity(req)));
    }

    @Transactional(readOnly = true)
    public TipoEgresoDTO findById(Long id) {
        return repo.findById(id)
                .map(mapper::toResponse)
                .orElseThrow(() -> new TipoEgresoException("Tipo de egreso no encontrado"));
    }

    @Transactional(readOnly = true)
    public Page<TipoEgresoDTO> findAll(Pageable pageable) {
        return repo.findAll(pageable).map(mapper::toResponse);
    }

    @Transactional
    public TipoEgresoDTO update(Long id, TipoEgresoRequest req) {
        var entity = repo.findById(id)
                .orElseThrow(() -> new TipoEgresoException("Tipo de egreso no encontrado"));
        entity.setNombre(req.nombre());
        entity.setDescripcion(req.descripcion());
        validarNombre(entity.getNombre());
        return mapper.toResponse(repo.save(entity));
    }

    @Transactional
    public void delete(Long id) {
        if (repo.findById(id).isEmpty()) {
            throw new TipoEgresoException("Tipo de egreso no encontrado");
        }
        repo.deleteById(id);
    }

    // 🔹 Validaciones de negocio
    private void validarNombre(String nombre) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new TipoEgresoException("El nombre del egreso es obligatorio");
        }
    }
}