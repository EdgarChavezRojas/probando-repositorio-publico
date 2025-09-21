package org.example.apprrhh.tipoContrato.application;

import lombok.RequiredArgsConstructor;
import org.example.apprrhh.tipoContrato.application.dto.TipoContratoDTO;
import org.example.apprrhh.tipoContrato.application.dto.TipoContratoRequest;
import org.example.apprrhh.tipoContrato.application.mapper.TipoContratoMapper;
import org.example.apprrhh.tipoContrato.domain.TipoContrato;
import org.example.apprrhh.tipoContrato.domain.TipoContratoRepository;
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
    public Optional<TipoContratoDTO> findById(Long id) {
        return tipoContratoRepository.findById(id)
                .map(tipoContratoMapper::toDto);
    }

    public TipoContratoDTO create(TipoContratoRequest request) {
        TipoContrato tipoContrato = tipoContratoMapper.toEntity(request);
        tipoContrato = tipoContratoRepository.save(tipoContrato);
        return tipoContratoMapper.toDto(tipoContrato);
    }

    public Optional<TipoContratoDTO> update(Long id, TipoContratoRequest request) {
        return tipoContratoRepository.findById(id)
                .map(tipoContrato -> {
                    tipoContratoMapper.updateEntityFromRequest(request, tipoContrato);
                    TipoContrato updatedTipoContrato = tipoContratoRepository.save(tipoContrato);
                    return tipoContratoMapper.toDto(updatedTipoContrato);
                });
    }

    public void deleteById(Long id) {
        tipoContratoRepository.deleteById(id);
    }
}
