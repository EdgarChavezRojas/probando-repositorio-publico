package org.example.apprrhh.capacitacion.application;

import lombok.RequiredArgsConstructor;
import org.example.apprrhh.capacitacion.application.dto.CapacitacionDTO;
import org.example.apprrhh.capacitacion.application.dto.CapacitacionRequest;
import org.example.apprrhh.capacitacion.application.dto.ConsolidadoCapacitacionDTO;
import org.example.apprrhh.capacitacion.application.mapper.CapacitacionMapper;
import org.example.apprrhh.capacitacion.domain.Capacitacion;
import org.example.apprrhh.capacitacion.domain.CapacitacionRepository;
import org.example.apprrhh.capacitacion.infrastructure.CapacitacionException;
import org.example.apprrhh.notificacion.application.event.CapacitacionEvent;
import org.example.apprrhh.shared.infrastructure.ValidationUtils;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CapacitacionService {

    private final CapacitacionRepository repository;
    private final CapacitacionMapper mapper;
    private final ApplicationEventPublisher publisher;
    @Transactional
    public CapacitacionDTO crear(CapacitacionRequest request) {
        validarRequest(request);

        if (repository.existsByEmpleadoAndCurso(request.idEmpleado(), request.idCurso())) {
            throw new CapacitacionException("El empleado ya tiene registrada esta capacitación.");
        }

        Capacitacion entity = mapper.toEntity(request);
        entity = repository.save(entity);
        publisher.publishEvent(new CapacitacionEvent(
                entity.getEmpleado().getIdEmpleado(),
                entity.getIdCapacitacion(),
                String.valueOf(entity.getCurso().getTitulo()),
                "ASIGNADA",
                String.valueOf(entity.getFecha())
        ));
        return mapper.toDTO(entity);
    }
    @Transactional
    public CapacitacionDTO actualizar(Long id, CapacitacionRequest request) {
        validarRequest(request);

        Capacitacion existente = repository.findById(id)
                .orElseThrow(() -> new CapacitacionException("Capacitación no encontrada"));

        var fechaAnterior = existente.getFecha();
        mapper.updateFromRequest(request, existente);
        existente = repository.save(existente);
        var accion = (fechaAnterior != null && !fechaAnterior.equals(existente.getFecha())) ? "REPROGRAMADA" : "ACTUALIZADA";
        publisher.publishEvent(new CapacitacionEvent(
                existente.getEmpleado().getIdEmpleado(),
                existente.getIdCapacitacion(),
                String.valueOf(existente.getCurso().getTitulo()),
                accion,
                String.valueOf(existente.getFecha())
        ));
        return mapper.toDTO(existente);
    }
    @Transactional
    public void eliminar(Long id) {
        var existente = repository.findById(id)
                .orElseThrow(() -> new CapacitacionException("No existe capacitación con ID " + id));
        repository.deleteById(id);
        publisher.publishEvent(new CapacitacionEvent(
                existente.getEmpleado().getIdEmpleado(),
                existente.getIdCapacitacion(),
                String.valueOf(existente.getCurso().getTitulo()),
                "CANCELADA",
                String.valueOf(existente.getFecha())
        ));
    }
    @Transactional(readOnly = true)
    public Page<CapacitacionDTO> listar(Pageable pageable) {
        return repository.findAll(pageable).map(mapper::toDTO);
    }
    @Transactional(readOnly = true)
    public Page<CapacitacionDTO> listarPorEmpleado(Long idEmpleado, Pageable pageable) {
        return repository.findByEmpleado(idEmpleado, pageable).map(mapper::toDTO);
    }
    @Transactional(readOnly = true)
    public Page<CapacitacionDTO> listarPorCurso(Long idCurso, Pageable pageable) {
        return repository.findByCurso(idCurso, pageable).map(mapper::toDTO);
    }
    @Transactional(readOnly = true)
    public Page<CapacitacionDTO> listarPorFecha(LocalDate desde, LocalDate hasta, Pageable pageable) {
        return repository.findByFechaBetween(desde, hasta, pageable).map(mapper::toDTO);
    }
    @Transactional(readOnly = true)
    public List<ConsolidadoCapacitacionDTO> obtenerConsolidado() {
        return repository.obtenerConsolidadoPorEmpleado();
    }
    @Transactional(readOnly = true)
    public Page<CapacitacionDTO> filtrar(Long idCurso, LocalDate desde, LocalDate hasta, Boolean certificado, Pageable pageable) {
        return repository.findByFiltros(idCurso, desde, hasta, certificado, pageable).map(mapper::toDTO);
    }


    private void validarRequest(CapacitacionRequest request) {
        ValidationUtils.notNull(request, "El request no puede ser nulo");
        ValidationUtils.notNull(request.idEmpleado(), "El empleado es obligatorio");
        ValidationUtils.notNull(request.idCurso(), "El curso es obligatorio");
        
        // Validar que el resultado no sea nulo o vacío
        ValidationUtils.notBlank(request.resultado(), "El resultado es obligatorio");
        
        // Validar que el resultado sea un número válido y esté entre 0 y 100
        try {
            double resultadoNum = Double.parseDouble(request.resultado().trim());
            ValidationUtils.validarRango(resultadoNum, 0.0, 100.0, "resultado");
            
            // Validar que si certificado es true, el resultado debe ser >= 70
            if (Boolean.TRUE.equals(request.certificado()) && resultadoNum < 70.0) {
                throw new CapacitacionException("No puede marcar como certificado si el resultado es menor a 70");
            }
        } catch (NumberFormatException e) {
            throw new CapacitacionException("El resultado debe ser un número válido entre 0 y 100");
        }
    }
}