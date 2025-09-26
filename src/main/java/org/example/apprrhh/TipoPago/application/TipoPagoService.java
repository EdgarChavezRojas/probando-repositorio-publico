package org.example.apprrhh.TipoPago.application;

import lombok.RequiredArgsConstructor;
import org.example.apprrhh.TipoPago.application.dto.TipoPagoDTO;
import org.example.apprrhh.TipoPago.application.dto.TipoPagoRequest;
import org.example.apprrhh.TipoPago.application.mapper.TipoPagoMapper;
import org.example.apprrhh.TipoPago.domain.TipoPago;
import org.example.apprrhh.TipoPago.domain.TipoPagoRepository;
import org.example.apprrhh.shared.infrastructure.ValidationUtils;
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

    @Transactional
    public TipoPagoDTO create(TipoPagoRequest request) {
        TipoPagoRequest safeRequest = sanitizeRequest(request);
        TipoPago tipoPago = tipoPagoMapper.toEntity(safeRequest);
        tipoPago = tipoPagoRepository.save(tipoPago);
        return tipoPagoMapper.toDto(tipoPago);
    }
    @Transactional
    public Optional<TipoPagoDTO> update(Long id, TipoPagoRequest request) {
        TipoPagoRequest safeRequest = sanitizeRequest(request);
        return tipoPagoRepository.findById(id)
                .map(tipoPago -> {
                    tipoPagoMapper.updateEntityFromRequest(safeRequest, tipoPago);
                    TipoPago updatedTipoPago = tipoPagoRepository.save(tipoPago);
                    return tipoPagoMapper.toDto(updatedTipoPago);
                });
    }
    @Transactional
    public void deleteById(Long id) {
        tipoPagoRepository.deleteById(id);
    }
    private TipoPagoRequest sanitizeRequest(TipoPagoRequest request) {
        String nombre = ValidationUtils.sanitizeXSS(request.nombre());
        String descripcion = ValidationUtils.sanitizeXSS(request.descripcion());
        return new TipoPagoRequest(nombre, descripcion);
    }
}