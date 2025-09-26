package org.example.apprrhh.tipoDependiente.application;

import lombok.RequiredArgsConstructor;
import org.example.apprrhh.tipoDependiente.application.dto.TipoDependienteDTO;
import org.example.apprrhh.tipoDependiente.application.dto.TipoDependienteRequest;
import org.example.apprrhh.tipoDependiente.application.mapper.TipoDependienteMapper;
import org.example.apprrhh.tipoDependiente.domain.TipoDependienteRepository;
import org.example.apprrhh.tipoDependiente.infrastructure.TipoDependienteException;
import org.example.apprrhh.shared.infrastructure.ValidationUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


@Service
@RequiredArgsConstructor
public class TipoDependienteService {

    private final TipoDependienteRepository repo;
    private final TipoDependienteMapper mapper;


    @Transactional
    public TipoDependienteDTO create(TipoDependienteRequest request) {
        TipoDependienteRequest safeRequest = sanitizeRequest(request);
        validate(safeRequest);
        var entity = mapper.toEntity(safeRequest);
        return mapper.toDto(repo.save(entity));
    }

    @Transactional
    public TipoDependienteDTO update(Long id, TipoDependienteRequest request) {
        TipoDependienteRequest safeRequest = sanitizeRequest(request);
        validate(safeRequest);
        var entity = repo.findById(id)
                .orElseThrow(() -> new TipoDependienteException("TipoDependiente no encontrado"));
        entity.setNombre(safeRequest.nombre());
        entity.setDescripcion(safeRequest.descripcion());
        return mapper.toDto(repo.save(entity));
    }

    @Transactional(readOnly = true)
    public Page<TipoDependienteDTO> listAll(Pageable pageable) {
        return repo.findAll(pageable)
                .map(mapper::toDto);
    }

    @Transactional
    public void delete(Long id) {
        if (repo.findById(id).isEmpty()) {
            throw new TipoDependienteException("No existe el tipo dependiente con id=" + id);
        }
        repo.deleteById(id);
    }

    private void validate(TipoDependienteRequest request) {
        repo.findByNombre(request.nombre()).ifPresent(existing -> {
            throw new TipoDependienteException("Ya existe un tipo dependiente con nombre: " + request.nombre());
        });
    }
    private TipoDependienteRequest sanitizeRequest(TipoDependienteRequest request) {
        String nombre = ValidationUtils.sanitizeXSS(request.nombre());
        String descripcion = ValidationUtils.sanitizeXSS(request.descripcion());
        return new TipoDependienteRequest(nombre, descripcion);
    }

}