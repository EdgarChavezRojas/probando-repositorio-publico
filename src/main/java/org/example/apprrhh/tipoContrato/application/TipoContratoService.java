package org.example.apprrhh.tipoContrato.application;

import lombok.RequiredArgsConstructor;
import org.example.apprrhh.tipoContrato.application.dto.TipoContratoDTO;
import org.example.apprrhh.tipoContrato.application.dto.TipoContratoRequest;
import org.example.apprrhh.tipoContrato.application.mapper.TipoContratoMapper;
import org.example.apprrhh.tipoContrato.domain.TipoContrato;
import org.example.apprrhh.tipoContrato.domain.TipoContratoRepository;
import org.example.apprrhh.shared.infrastructure.ValidationUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class TipoContratoService {
    private final TipoContratoRepository tipoContratoRepository;
    private final TipoContratoMapper tipoContratoMapper;

    @Transactional(readOnly = true)
    public Page<TipoContratoDTO> findAll(Pageable pageable) {
        return tipoContratoRepository.findAll(pageable)
                .map(tipoContratoMapper::toDto);
    }

    @Transactional(readOnly = true)
    public List<TipoContratoDTO> findAll() {
        return tipoContratoRepository.findAll().stream()
                .map(tipoContratoMapper::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public Optional<TipoContratoDTO> findById(Long id) {
        return tipoContratoRepository.findById(id)
                .map(tipoContratoMapper::toDto);
    }

    @Transactional
    public TipoContratoDTO create(TipoContratoRequest request) {
        TipoContratoRequest safeRequest = sanitizeRequest(request);
        TipoContrato tipoContrato = tipoContratoMapper.toEntity(safeRequest);
        tipoContrato = tipoContratoRepository.save(tipoContrato);
        return tipoContratoMapper.toDto(tipoContrato);
    }
    @Transactional
    public Optional<TipoContratoDTO> update(Long id, TipoContratoRequest request) {
        TipoContratoRequest safeRequest = sanitizeRequest(request);
        return tipoContratoRepository.findById(id)
                .map(tipoContrato -> {
                    tipoContratoMapper.updateEntityFromRequest(safeRequest, tipoContrato);
                    TipoContrato updatedTipoContrato = tipoContratoRepository.save(tipoContrato);
                    return tipoContratoMapper.toDto(updatedTipoContrato);
                });
    }
    @Transactional
    public void deleteById(Long id) {
        tipoContratoRepository.deleteById(id);
    }

    private TipoContratoRequest sanitizeRequest(TipoContratoRequest request) {
        String nombre = ValidationUtils.sanitizeXSS(request.nombre());
        String descripcion = ValidationUtils.sanitizeXSS(request.descripcion());
        String regimen = ValidationUtils.sanitizeXSS(request.regimen());
        Integer duracionMeses = request.duracionMeses();
        return new TipoContratoRequest(nombre, descripcion, regimen, duracionMeses);
    }
}
