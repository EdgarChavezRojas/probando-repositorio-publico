package org.example.apprrhh.nominaAprobacion.application;

import lombok.RequiredArgsConstructor;
import org.example.apprrhh.auth.domain.UsuarioRepository;
import org.example.apprrhh.nominaAprobacion.application.dto.NominaAprobacionDTO;
import org.example.apprrhh.nominaAprobacion.application.dto.NominaAprobacionRequest;
import org.example.apprrhh.nominaAprobacion.application.dto.NominaAprobacionUpdateRequest;
import org.example.apprrhh.nominaAprobacion.application.mapper.NominaAprobacionMapper;
import org.example.apprrhh.nominaAprobacion.domain.NominaAprobacion;
import org.example.apprrhh.nominaAprobacion.domain.NominaAprobacionRepository;
import org.example.apprrhh.nominaAprobacion.infrastructure.NominaAprobacionException;
import org.example.apprrhh.nomina.domain.NominaRepository;
import org.example.apprrhh.pasoFlujo.domain.PasoFlujoRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class NominaAprobacionService {

    private final NominaAprobacionRepository repository;
    private final NominaRepository nominaRepository;
    private final PasoFlujoRepository pasoFlujoRepository;
    private final UsuarioRepository usuarioRepository;
    private final NominaAprobacionMapper mapper;

    @Transactional
    public NominaAprobacionDTO crear(NominaAprobacionRequest request) {
        NominaAprobacionRequest safeRequest = sanitizeRequest(request);
        validarCreate(safeRequest);
        NominaAprobacion entity = mapper.toEntity(safeRequest);
        entity.setNomina(nominaRepository.findById(safeRequest.idNomina()).orElseThrow(
                () -> new NominaAprobacionException("No existe nómina con ID %d".formatted(safeRequest.idNomina()))
        ));
        entity.setPaso(pasoFlujoRepository.findById(safeRequest.idPaso()).orElseThrow(
                () -> new NominaAprobacionException("No existe paso con ID %d".formatted(safeRequest.idPaso()))
        ));
        entity.setUsuario(usuarioRepository.findById(safeRequest.idUsuario()).orElseThrow(
                () -> new NominaAprobacionException("No existe usuario con ID %d".formatted(safeRequest.idUsuario()))
        ));
        return mapper.toDTO(repository.save(entity));
    }

    @Transactional
    public NominaAprobacionDTO actualizar(Long id, NominaAprobacionUpdateRequest update) {
        NominaAprobacionUpdateRequest safeUpdate = sanitizeUpdateRequest(update);
        var entity = repository.findById(id)
                .orElseThrow(() -> new NominaAprobacionException("No existe aprobación con ID " + id));
        // Solo permitimos cambiar decision/comentario; congelamos nomina/paso/usuario.
        mapper.updateFromRequest(safeUpdate, entity);
        entity.setFecha(java.time.LocalDateTime.now());

        return mapper.toDTO(repository.save(entity));
    }

    @Transactional
    public void eliminar(Long id) {
        if (repository.findById(id).isEmpty()) {
            throw new NominaAprobacionException("No existe aprobación con ID " + id);
        }
        repository.deleteById(id);
    }

    /* ===== QUERIES ===== */

    @Transactional(readOnly = true)
    public NominaAprobacionDTO obtenerPorId(Long id) {
        return repository.findById(id)
                .map(mapper::toDTO)
                .orElseThrow(() -> new NominaAprobacionException("No existe aprobación con ID %d".formatted(id)));
    }

    @Transactional(readOnly = true)
    public Page<NominaAprobacionDTO> listar(Pageable pageable) {
        return repository.findAll(pageable).map(mapper::toDTO);
    }

    @Transactional(readOnly = true)
    public Page<NominaAprobacionDTO> listarPorNomina(Long idNomina, Pageable pageable) {
        return repository.findByNominaId(idNomina, pageable).map(mapper::toDTO);
    }
    @Transactional(readOnly = true)
    public Page<NominaAprobacionDTO> filtrarPorUsuarioYFecha(
            Long idUsuario,
            LocalDateTime desde,
            LocalDateTime hasta,
            Pageable pageable) {

        // Default: últimos 30 días si no pasan fechas
        if (desde == null && hasta == null) {
            hasta = LocalDateTime.now();
            desde = hasta.minusDays(30);
        }

        // Si solo mandan "desde"
        if (hasta == null) {
            hasta = LocalDateTime.now();
        }

        // Si solo mandan "hasta"
        if (desde == null) {
            desde = hasta.minusDays(30);
        }

        if (desde.isAfter(hasta)) {
            throw new NominaAprobacionException("La fecha 'desde' no puede ser posterior a la fecha 'hasta'");
        }

        return repository.findByUsuarioIdAndFechaBetween(idUsuario, desde, hasta, pageable)
                .map(mapper::toDTO);
    }
    private void validarCreate(NominaAprobacionRequest request) {
        if (nominaRepository.findById(request.idNomina()).isEmpty()) {
            throw new NominaAprobacionException("No existe nómina con ID %d".formatted(request.idNomina()));
        }
        if (pasoFlujoRepository.findById(request.idPaso()).isEmpty()) {
            throw new NominaAprobacionException("No existe paso con ID %d".formatted(request.idPaso()));
        }
        if (usuarioRepository.findById(request.idUsuario()).isEmpty()) {
            throw new NominaAprobacionException("No existe usuario con ID %d".formatted(request.idUsuario()));
        }
        if (repository.existsByNominaIdAndPasoId(request.idNomina(), request.idPaso())) {
            throw new NominaAprobacionException("Ya existe una aprobación para esa nómina en ese paso");
        }

    }
    private NominaAprobacionRequest sanitizeRequest(NominaAprobacionRequest request) {
        String safeDecision = org.example.apprrhh.shared.infrastructure.ValidationUtils.sanitizeXSS(request.decision());
        String safeComentario = request.comentario() != null ? org.example.apprrhh.shared.infrastructure.ValidationUtils.sanitizeXSS(request.comentario()) : null;
        return new NominaAprobacionRequest(
                request.idNomina(),
                request.idPaso(),
                request.idUsuario(),
                safeDecision,
                safeComentario
        );
    }

    private NominaAprobacionUpdateRequest sanitizeUpdateRequest(NominaAprobacionUpdateRequest request) {
        String safeDecision = org.example.apprrhh.shared.infrastructure.ValidationUtils.sanitizeXSS(request.decision());
        String safeComentario = request.comentario() != null ? org.example.apprrhh.shared.infrastructure.ValidationUtils.sanitizeXSS(request.comentario()) : null;
        return new NominaAprobacionUpdateRequest(safeDecision, safeComentario);
    }
}