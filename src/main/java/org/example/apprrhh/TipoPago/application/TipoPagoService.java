package org.example.apprrhh.TipoPago.application;

import lombok.RequiredArgsConstructor;
import org.example.apprrhh.TipoPago.application.dto.TipoPagoDTO;
import org.example.apprrhh.TipoPago.application.dto.TipoPagoRequest;
import org.example.apprrhh.TipoPago.application.mapper.TipoPagoMapper;
import org.example.apprrhh.TipoPago.domain.TipoPago;
import org.example.apprrhh.TipoPago.domain.TipoPagoRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class TipoPagoService {
    private final TipoPagoRepository tipoPagoRepository;
    private final TipoPagoMapper tipoPagoMapper;

    @Transactional(readOnly = true)
    public Page<TipoPagoDTO> findAll(Pageable pageable) {
        return tipoPagoRepository.findAll(pageable)
                .map(tipoPagoMapper::toDto);
    }

    @Transactional(readOnly = true)
    public Optional<TipoPagoDTO> findById(Long id) {
        return tipoPagoRepository.findById(id)
                .map(tipoPagoMapper::toDto);
    }

    public TipoPagoDTO create(TipoPagoRequest request) {
        TipoPago tipoPago = tipoPagoMapper.toEntity(request);
        tipoPago = tipoPagoRepository.save(tipoPago);
        return tipoPagoMapper.toDto(tipoPago);
    }

    public Optional<TipoPagoDTO> update(Long id, TipoPagoRequest request) {
        return tipoPagoRepository.findById(id)
                .map(tipoPago -> {
                    tipoPagoMapper.updateEntityFromRequest(request, tipoPago);
                    TipoPago updatedTipoPago = tipoPagoRepository.save(tipoPago);
                    return tipoPagoMapper.toDto(updatedTipoPago);
                });
    }

    public void deleteById(Long id) {
        tipoPagoRepository.deleteById(id);
    }
}