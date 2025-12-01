package org.example.apprrhh.movVacacional.application;
import lombok.RequiredArgsConstructor;
import org.example.apprrhh.empleado.domain.EmpleadoRepository;
import org.example.apprrhh.movVacacional.application.dto.MovVacacionalDTO;
import org.example.apprrhh.movVacacional.application.dto.MovVacacionalRequest;
import org.example.apprrhh.movVacacional.application.mapper.MovVacacionalMapper;
import org.example.apprrhh.movVacacional.domain.MovVacacional;
import org.example.apprrhh.movVacacional.domain.MovVacacionalRepository;
import org.example.apprrhh.movVacacional.infrastructure.MovVacacionalException;
import org.example.apprrhh.politicaVacaciones.domain.PoliticaVacacionesRepository;
import org.example.apprrhh.shared.infrastructure.ValidationUtils;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class MovVacacionalService {

    private final MovVacacionalRepository repository;
    private final EmpleadoRepository empleadoRepo;
    private final PoliticaVacacionesRepository politicaRepo;
    private final MovVacacionalMapper mapper;



    private MovVacacionalRequest sanitizeRequest(MovVacacionalRequest request) {
        String tipo = ValidationUtils.sanitizeXSS(request.tipo());
        String origen = ValidationUtils.sanitizeXSS(request.origen());
        // Si hay más campos String, sanitízalos aquí
        return new MovVacacionalRequest(
            request.idEmpleado(),
                request.idPolitica(),
                tipo,
                request.dias(),
            request.fecha(),
            origen,
            request.idOrigen()

        );
    }

    @Transactional
    public MovVacacionalDTO crear(MovVacacionalRequest request) {
        MovVacacionalRequest safeRequest = sanitizeRequest(request);
        validarRequest(safeRequest);
        var empleado = empleadoRepo.findById(safeRequest.idEmpleado())
                .orElseThrow(() -> new MovVacacionalException("Empleado no encontrado"));
        var politica = safeRequest.idPolitica() != null ?
                politicaRepo.findById(safeRequest.idPolitica())
                        .orElseThrow(() -> new MovVacacionalException("Política no encontrada")) : null;
        MovVacacional entity = mapper.toEntity(safeRequest);
        entity.setEmpleado(empleado);
        entity.setPolitica(politica);
        return mapper.toDTO(repository.save(entity));
    }

    @Transactional(readOnly = true)
    public MovVacacionalDTO obtenerPorId(Long id) {
        return mapper.toDTO(repository.findById(id)
                .orElseThrow(() -> new MovVacacionalException("Movimiento no encontrado")));
    }

    @Transactional(readOnly = true)
    public Page<MovVacacionalDTO> listar(Pageable pageable) {
        return repository.findAll(pageable).map(mapper::toDTO);
    }

    @Transactional
    public MovVacacionalDTO actualizar(Long id, MovVacacionalRequest request) {
        MovVacacionalRequest safeRequest = sanitizeRequest(request);
        validarRequest(safeRequest);
        MovVacacional existente = repository.findById(id)
                .orElseThrow(() -> new MovVacacionalException("Movimiento no encontrado"));
        mapper.updateFromRequest(safeRequest, existente);
        var empleado = empleadoRepo.findById(safeRequest.idEmpleado())
                .orElseThrow(() -> new MovVacacionalException("Empleado no encontrado"));
        existente.setEmpleado(empleado);
        if (safeRequest.idPolitica() != null) {
            var politica = politicaRepo.findById(safeRequest.idPolitica())
                    .orElseThrow(() -> new MovVacacionalException("Política no encontrada"));
            existente.setPolitica(politica);
        } else {
            existente.setPolitica(null);
        }

        return mapper.toDTO(repository.save(existente));
    }

    @Transactional
    public void eliminar(Long id) {
        if (repository.findById(id).isEmpty())
            throw new MovVacacionalException("No existe movimiento con ID " + id);
        repository.deleteById(id);
    }


    @Transactional(readOnly = true)
    public Page<MovVacacionalDTO> filtrarPorFechas(LocalDate desde, LocalDate hasta, Pageable pageable) {
        return repository.findByFechaBetween(desde, hasta, pageable).map(mapper::toDTO);
    }

    @Transactional(readOnly = true)
    public Page<MovVacacionalDTO> filtrarPorTipo(String tipo, Pageable pageable) {
        return repository.findByTipo(tipo, pageable).map(mapper::toDTO);
    }

    @Transactional(readOnly = true)
    public Page<MovVacacionalDTO> filtrarPorOrigen(String origen, Pageable pageable) {
        return repository.findByOrigen(origen, pageable).map(mapper::toDTO);
    }
    @Transactional(readOnly = true)
    public Page<MovVacacionalDTO> listarPorEmpleado(Long idEmpleado, Pageable pageable) {
        if (idEmpleado == null || idEmpleado <= 0) {
            throw new MovVacacionalException("idEmpleado inválido");
        }
        if (!empleadoRepo.existsById(idEmpleado)) {
            throw new MovVacacionalException("Empleado no encontrado (id=" + idEmpleado + ")");
        }
        return repository.findByEmpleado(idEmpleado, pageable).map(mapper::toDTO);
    }

    private void validarRequest(MovVacacionalRequest request) {
        // Permitir fechas futuras solo cuando el origen es SOLICITUD (solicitudes de vacaciones aprobadas)
        // Las solicitudes pueden ser aprobadas con fechas futuras
        if (request.fecha().isAfter(LocalDate.now()) && 
            (request.origen() == null || !request.origen().equalsIgnoreCase("SOLICITUD"))) {
            throw new MovVacacionalException("La fecha no puede ser futura");
        }
        if (request.tipo() == null) throw new MovVacacionalException("Debe especificar un tipo de movimiento");
        if (request.origen() == null) throw new MovVacacionalException("Debe especificar un origen válido");
    }
}