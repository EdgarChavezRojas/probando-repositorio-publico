package org.example.apprrhh.tipoIngreso.application;

import lombok.RequiredArgsConstructor;
import org.example.apprrhh.tipoIngreso.application.dto.TipoIngresoDTO;
import org.example.apprrhh.tipoIngreso.application.dto.TipoIngresoRequest;
import org.example.apprrhh.tipoIngreso.application.mapper.TipoIngresoMapper;
import org.example.apprrhh.tipoIngreso.domain.TipoIngresoRepository;
import org.example.apprrhh.tipoIngreso.infrastructure.TipoIngresoException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;


@Service
@RequiredArgsConstructor
public class TipoIngresoService {
    private final TipoIngresoRepository repo;
    private final TipoIngresoMapper mapper;
    @Transactional
    public TipoIngresoDTO create(TipoIngresoRequest req) {
        validarFactor(req.factor());
        return mapper.toResponse(repo.save(mapper.toEntity(req)));
    }

    @Transactional(readOnly = true)
    public TipoIngresoDTO findById(Long id) {
        return repo.findById(id)
                .map(mapper::toResponse)
                .orElseThrow(() -> new TipoIngresoException("Tipo de ingreso no encontrado"));
    }

    @Transactional(readOnly = true)
    public Page<TipoIngresoDTO> findAll(Pageable pageable) {
        return repo.findAll(pageable).map(mapper::toResponse);
    }

    @Transactional
    public TipoIngresoDTO update(Long id, TipoIngresoRequest req) {
        var entity = repo.findById(id)
                .orElseThrow(() -> new TipoIngresoException("Tipo de ingreso no encontrado"));
        entity.setNombre(req.nombre());
        entity.setDescripcion(req.descripcion());
        entity.setEsHoraExtra(req.esHoraExtra());
        entity.setFactor(req.factor());
        validarFactor(entity.getFactor());
        return mapper.toResponse(repo.save(entity));
    }

    @Transactional
    public void delete(Long id) {
        if (repo.findById(id).isEmpty()) {
            throw new TipoIngresoException("Tipo de ingreso no encontrado");
        }
        repo.deleteById(id);
    }

    // 🔹 Validaciones de negocio
    private void validarFactor(BigDecimal factor) {
        if (factor.compareTo(BigDecimal.ZERO) <= 0) {
            throw new TipoIngresoException("El factor debe ser mayor a 0");
        }
    }
}
