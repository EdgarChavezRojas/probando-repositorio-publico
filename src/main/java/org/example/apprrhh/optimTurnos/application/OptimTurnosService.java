package org.example.apprrhh.optimTurnos.application;

import lombok.RequiredArgsConstructor;
import org.example.apprrhh.modeloIA.domain.ModeloIARepository;
import org.example.apprrhh.optimTurnos.application.dto.OptimTurnosDTO;
import org.example.apprrhh.optimTurnos.application.dto.OptimTurnosRequest;
import org.example.apprrhh.optimTurnos.application.mapper.OptimTurnosMapper;
import org.example.apprrhh.optimTurnos.domain.OptimTurnos;
import org.example.apprrhh.optimTurnos.domain.OptimTurnosRepository;
import org.example.apprrhh.optimTurnos.infrastructure.OptimTurnosException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

import static org.example.apprrhh.shared.infrastructure.ValidationUtils.*;


@Service
@RequiredArgsConstructor
public class OptimTurnosService {

    private final OptimTurnosRepository repository;
    private final OptimTurnosMapper mapper;
    private final ModeloIARepository modeloIARepository;



    @Transactional
    public OptimTurnosDTO crear(OptimTurnosRequest request) {
        OptimTurnosRequest safeRequest = sanitizeRequest(request);
        validarRequest(safeRequest);
        OptimTurnos entity = mapper.toEntity(safeRequest);
        return mapper.toDTO(repository.save(entity));
    }

    @Transactional(readOnly = true)
    public OptimTurnosDTO obtener(Long id) {
        validarId(id, "id");
        OptimTurnos entity = repository.findById(id)
                .orElseThrow(() -> new OptimTurnosException("Optimización no encontrada (id=" + id + ")"));
        return mapper.toDTO(entity);
    }

    @Transactional(readOnly = true)
    public Page<OptimTurnosDTO> listar(Pageable pageable) {
        return repository.findAll(pageable).map(mapper::toDTO);
    }

    @Transactional
    public OptimTurnosDTO actualizar(Long id, OptimTurnosRequest request) {
        validarId(id, "id");
        OptimTurnosRequest safeRequest = sanitizeRequest(request);
        OptimTurnos existente = repository.findById(id)
                .orElseThrow(() -> new OptimTurnosException("No existe OptimTurnos con id " + id));
        if (safeRequest.idModelo() != null &&
                (existente.getModelo() == null ||
                        !safeRequest.idModelo().equals(existente.getModelo().getIdModelo()))) {
            var modelo = modeloIARepository.findById(safeRequest.idModelo())
                    .orElseThrow(() -> new OptimTurnosException("Modelo IA no encontrado: " + safeRequest.idModelo()));
            existente.setModelo(modelo);
        }
        mapper.updateFromRequest(safeRequest, existente);
            existente.setTs(java.time.LocalDateTime.now());
        return mapper.toDTO(repository.save(existente));
    }

    @Transactional
    public void eliminar(Long id) {
        validarId(id, "id");
        if (repository.findById(id).isEmpty()) {
            throw new OptimTurnosException("No existe optimización con id=" + id);
        }
        repository.deleteById(id);
    }


    @Transactional(readOnly = true)
    public Page<OptimTurnosDTO> listarPorPeriodo(String periodo, Pageable pageable) {
        validarTextoNoVacio(periodo, "periodo");
        if (!periodo.matches("\\d{4}-\\d{2}")) {
            throw new OptimTurnosException("El periodo debe tener formato yyyy-MM");
        }
        return repository.findByPeriodo(periodo, pageable).map(mapper::toDTO);
    }

    @Transactional(readOnly = true)
    public Page<OptimTurnosDTO> listarPorModelo(Long idModelo, Pageable pageable) {
        validarId(idModelo, "idModelo");
        return repository.findByModelo(idModelo, pageable).map(mapper::toDTO);
    }

    @Transactional(readOnly = true)
    public Page<OptimTurnosDTO> listarRecientes(Pageable pageable) {
        return repository.findRecientes(pageable).map(mapper::toDTO);
    }
    @Transactional(readOnly = true)
    public Page<OptimTurnosDTO> listarPorRangoFechas(LocalDateTime desde, LocalDateTime hasta, Pageable pageable) {
        if (desde == null || hasta == null) {
            throw new OptimTurnosException("Debe proporcionar fechas válidas (desde, hasta)");
        }
        if (desde.isAfter(hasta)) {
            throw new OptimTurnosException("La fecha 'desde' no puede ser posterior a 'hasta'");
        }
        return repository.findByPeriodoFechas(desde, hasta, pageable).map(mapper::toDTO);
    }


    @Transactional(readOnly = true)
    public List<String> obtenerResumenPorPeriodo() {
        List<Object[]> raw = repository.obtenerResumenPorPeriodo();
        return raw.stream()
                .map(arr -> {
                    String periodo = (String) arr[0];
                    Long cantidad = (Long) arr[1];
                    LocalDateTime ultimaEjecucion = (LocalDateTime) arr[2];
                    return String.format("Periodo: %s | Registros: %d | Última ejecución: %s",
                            periodo, cantidad, ultimaEjecucion);
                })
                .toList();
    }

    private void validarRequest(OptimTurnosRequest request) {
        validarTextoNoVacio(request.periodo(), "periodo");

        if (!request.periodo().matches("\\d{4}-\\d{2}")) {
            throw new OptimTurnosException("El periodo debe tener formato yyyy-MM");
        }
        validarId(request.idModelo(), "idModelo");
        validarJson(request.parametrosJson(), "parametrosJson");
        validarJson(request.resultadoJson(), "resultadoJson");


        if (repository.existsByPeriodoAndModelo(request.periodo(), request.idModelo())) {
            throw new OptimTurnosException(
                    "Ya existe un resultado de optimización para periodo " + request.periodo() +
                            " y modelo " + request.idModelo()
            );
        }
    }
    private OptimTurnosRequest sanitizeRequest(OptimTurnosRequest request) {
        String safePeriodo = org.example.apprrhh.shared.infrastructure.ValidationUtils.sanitizeXSS(request.periodo());
        String safeParametrosJson = org.example.apprrhh.shared.infrastructure.ValidationUtils.sanitizeXSS(request.parametrosJson());
        String safeResultadoJson = org.example.apprrhh.shared.infrastructure.ValidationUtils.sanitizeXSS(request.resultadoJson());
        return new OptimTurnosRequest(
                safePeriodo,
                safeParametrosJson,
                safeResultadoJson,
                request.idModelo()
        );
    }
}