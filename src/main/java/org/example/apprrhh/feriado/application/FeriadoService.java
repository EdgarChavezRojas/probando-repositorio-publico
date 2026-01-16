package org.example.apprrhh.feriado.application;

import lombok.RequiredArgsConstructor;
import org.example.apprrhh.feriado.application.dto.FeriadoDTO;
import org.example.apprrhh.feriado.application.dto.FeriadoRequest;
import org.example.apprrhh.feriado.application.mapper.FeriadoMapper;
import org.example.apprrhh.feriado.domain.Feriado;
import org.example.apprrhh.feriado.domain.FeriadoRepository;
import org.example.apprrhh.feriado.infrastructure.FeriadoBusinessException;
import org.example.apprrhh.sucursal.domain.Sucursal;
import org.example.apprrhh.sucursal.domain.SucursalRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Optional;

import static org.example.apprrhh.shared.infrastructure.ValidationUtils.sanitizeXSS;

@Service
@RequiredArgsConstructor
@Transactional
public class FeriadoService {
    private final FeriadoRepository feriadoRepository;
    private final FeriadoMapper feriadoMapper;
    private final SucursalRepository sucursalRepository;

    @Transactional(readOnly = true)
    public Page<FeriadoDTO> findAll(Pageable pageable) {
        return feriadoRepository.findAll(pageable)

                .map(feriadoMapper::toDto)
                ;
    }

    @Transactional(readOnly = true)
    public Optional<FeriadoDTO> findById(Long id) {
        return feriadoRepository.findById(id)
                .map(feriadoMapper::toDto);
    }


    @Transactional
    public FeriadoDTO create(FeriadoRequest request) {
        FeriadoRequest safeRequest = sanitizeFeriadoRequest(request);
        validateBusinessRules(safeRequest);
        Feriado feriado = feriadoMapper.toEntity(safeRequest);
        if (safeRequest.sucursalId() != null) {
            Sucursal sucursal = sucursalRepository.findById(safeRequest.sucursalId())
                    .orElseThrow(() -> new FeriadoBusinessException("Sucursal no encontrada con ID: %d".formatted(safeRequest.sucursalId())));
            feriado.setSucursal(sucursal);
            feriado.setPais(null); // Si hay sucursal, no se guarda país
        } else if (safeRequest.pais() != null && !safeRequest.pais().isBlank()) {
            feriado.setSucursal(null);
            feriado.setPais(safeRequest.pais());
        } else {
            throw new FeriadoBusinessException("Debe especificar país o sucursal");
        }
        feriado = feriadoRepository.save(feriado);
        return feriadoMapper.toDto(feriado);
    }

    @Transactional
    public Optional<FeriadoDTO> update(Long id, FeriadoRequest request) {
        FeriadoRequest safeRequest = sanitizeFeriadoRequest(request);
        validateBusinessRules(safeRequest);
        return feriadoRepository.findById(id)
                .map(feriado -> {
                    feriadoMapper.updateEntityFromRequest(safeRequest, feriado);
                    if (safeRequest.sucursalId() != null) {
                        Sucursal sucursal = sucursalRepository.findById(safeRequest.sucursalId())
                                .orElseThrow(() -> new FeriadoBusinessException("Sucursal no encontrada"));
                        feriado.setSucursal(sucursal);
                        feriado.setPais(null);
                    } else if (safeRequest.pais() != null && !safeRequest.pais().isBlank()) {
                        feriado.setSucursal(null);
                        feriado.setPais(safeRequest.pais());
                    } else {
                        throw new FeriadoBusinessException("Debe especificar país o sucursal");
                    }
                    Feriado updatedFeriado = feriadoRepository.save(feriado);
                    return feriadoMapper.toDto(updatedFeriado);
                });
    }

    @Transactional
    public void deleteById(Long id) {
        feriadoRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public Page<FeriadoDTO> findByPais(String pais, Pageable pageable) {
        return feriadoRepository.findByPais(pais, pageable)
                .map(feriadoMapper::toDto)
                ;
    }

    @Transactional(readOnly = true)
    public Page<FeriadoDTO> findBySucursalId(Long sucursalId, Pageable pageable) {
        return feriadoRepository.findBySucursalId(sucursalId, pageable)
                .map(feriadoMapper::toDto)
                ;
    }

    @Transactional(readOnly = true)
    public boolean esDiaFeriado(LocalDate fecha, String pais, Long sucursalId) {
        if (pais != null) {
            return feriadoRepository.existsByPaisAndFecha(pais, fecha);
        } else if (sucursalId != null) {
            return feriadoRepository.existsBySucursalIdAndFecha(sucursalId, fecha);
        }
        return false;
    }

    @Transactional(readOnly = true)
    public Page<FeriadoDTO> byRango(LocalDate from, LocalDate to, Pageable pageable) { return feriadoRepository.byRango(from,to,pageable).map(feriadoMapper::toDto); }


    private void validateBusinessRules(FeriadoRequest request) {
        validateFecha(request.fecha());
        validateUnicidad(request);
        validatePaisSucursal(request);
    }

    private void validateFecha(LocalDate fecha) {
        if (fecha.isBefore(LocalDate.of(2000, 1, 1))) {
            throw new FeriadoBusinessException("La fecha no puede ser anterior al año 2000");
        }

        if (fecha.isAfter(LocalDate.now().plusYears(5))) {
            throw new FeriadoBusinessException("La fecha no puede ser más de 5 años en el futuro");
        }
    }

    private void validateUnicidad(FeriadoRequest request) {
        if (request.pais() != null) {
            if (feriadoRepository.existsByPaisAndFecha(request.pais(), request.fecha())) {
                throw new FeriadoBusinessException(
                        "Ya existe un feriado para el país %s en la fecha %s".formatted(request.pais(), request.fecha())
                );
            }
        } else if (request.sucursalId() != null && feriadoRepository.existsBySucursalIdAndFecha(request.sucursalId(), request.fecha()) ) {
                throw new FeriadoBusinessException(
                        "Ya existe un feriado para la sucursal con ID %d en la fecha %s".formatted(request.sucursalId(), request.fecha())
                );

        }
    }


    private void validatePaisSucursal(FeriadoRequest request) {
        if (request.pais() != null && request.sucursalId() != null) {
            throw new FeriadoBusinessException("Solo se puede especificar país o sucursal, no ambos");
        }
        if ((request.pais() == null || request.pais().isBlank()) && request.sucursalId() == null) {
            throw new FeriadoBusinessException("Debe especificar país o sucursal");
        }
    }
    private FeriadoRequest sanitizeFeriadoRequest(FeriadoRequest request) {
        String safePais = request.pais() != null ? sanitizeXSS(request.pais()) : null;
        String safeDescripcion = sanitizeXSS(request.descripcion());
        return new FeriadoRequest(
                safePais,
                request.fecha(),
                safeDescripcion,
                request.sucursalId()
        );
    }

}