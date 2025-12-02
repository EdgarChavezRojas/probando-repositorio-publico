package org.example.apprrhh.analisisSentimiento.application;

import lombok.RequiredArgsConstructor;
import org.example.apprrhh.analisisSentimiento.application.dto.AnalisisSentimientoDTO;
import org.example.apprrhh.analisisSentimiento.application.dto.AnalisisSentimientoRequest;
import org.example.apprrhh.analisisSentimiento.application.mapper.AnalisisSentimientoMapper;
import org.example.apprrhh.analisisSentimiento.domain.AnalisisSentimiento;
import org.example.apprrhh.analisisSentimiento.domain.AnalisisSentimientoRepository;
import org.example.apprrhh.analisisSentimiento.domain.OrigenSentimiento;
import org.example.apprrhh.analisisSentimiento.infrastructure.AnalisisSentimientoException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AnalisisSentimientoService {

    private final AnalisisSentimientoRepository repository;
    private final AnalisisSentimientoMapper mapper;

    @Transactional
    public AnalisisSentimientoDTO crear(AnalisisSentimientoRequest request) {
        validar(request);
        AnalisisSentimiento entity = mapper.toEntity(request);
        return mapper.toDTO(repository.save(entity));
    }
    @Transactional
    public AnalisisSentimientoDTO actualizar(Long id, AnalisisSentimientoRequest request) {
        validar(request);
        AnalisisSentimiento existente = repository.findById(id)
                .orElseThrow(() -> new AnalisisSentimientoException("No existe análisis con ID %d".formatted(id)));
        existente.setTexto(request.texto());
        existente.setScore(request.score());
        existente.setOrigen(request.origen());
        return mapper.toDTO(repository.save(existente));
    }
    @Transactional
    public void eliminar(Long id) {
        if (repository.findById(id).isEmpty()) {
            throw new AnalisisSentimientoException("No existe análisis con ID %d".formatted(id));
        }
        repository.deleteById(id);
    }
    @Transactional(readOnly = true)
    public Page<AnalisisSentimientoDTO> listar(Pageable pageable) {
        return repository.findAll(pageable).map(mapper::toDTO);
    }
    @Transactional(readOnly = true)
    public Page<AnalisisSentimientoDTO> listarPorEmpleado(Long idEmpleado, Pageable pageable) {
        return repository.findByEmpleado(idEmpleado, pageable).map(mapper::toDTO);
    }
    @Transactional(readOnly = true)
    public List<Object[]> estadisticasPorOrigen() {
        return repository.estadisticasPorOrigen();
    }
    @Transactional(readOnly = true)
    public List<Object[]> tendenciaDiaria() {
        return repository.tendenciaDiaria();
    }
    @Transactional(readOnly = true)
    public Optional<AnalisisSentimiento> findById(Long id) {
        return repository.findById(id);
    }
    @Transactional(readOnly = true)
    public Page<AnalisisSentimiento> obtenerPorOrigen(String origen, Pageable pageable) {
        if (origen == null || origen.isBlank()) {
            throw new AnalisisSentimientoException("El origen no puede estar vacío");
        }
        return repository.findByOrigen(OrigenSentimiento.valueOf(origen), pageable);
    }
    @Transactional(readOnly = true)
    public Page<AnalisisSentimiento> obtenerPorRangoFechas(LocalDateTime desde, LocalDateTime hasta, Pageable pageable) {
        if (desde == null || hasta == null) {
            throw new AnalisisSentimientoException("Las fechas no pueden ser nulas");
        }
        if (hasta.isBefore(desde)) {
            throw new AnalisisSentimientoException("La fecha hasta no puede ser anterior a la fecha desde");
        }
        return repository.findByRangoFechas(desde, hasta, pageable);
    }

    private void validar(AnalisisSentimientoRequest request) {
        if (request.texto() == null || request.texto().isBlank())
            throw new AnalisisSentimientoException("El texto no puede estar vacío");
        if (request.score() == null || request.score() < -1.0 || request.score() > 1.0)
            throw new AnalisisSentimientoException("El score debe estar entre -1 y 1");
    }
}