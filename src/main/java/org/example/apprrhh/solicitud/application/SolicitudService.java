package org.example.apprrhh.solicitud.application;

import lombok.RequiredArgsConstructor;
import org.example.apprrhh.empleado.domain.Empleado;
import org.example.apprrhh.empleado.domain.EmpleadoRepository;
import org.example.apprrhh.notificacion.application.event.SolicitudEstadoEvent;
import org.example.apprrhh.shared.infrastructure.ValidationUtils;
import org.example.apprrhh.solicitud.application.dto.EstadisticaEstadoDTO;
import org.example.apprrhh.solicitud.application.dto.SolicitudDTO;
import org.example.apprrhh.solicitud.application.dto.SolicitudRequest;
import org.example.apprrhh.solicitud.application.mapper.SolicitudMapper;
import org.example.apprrhh.solicitud.domain.EstadoSolicitud;
import org.example.apprrhh.solicitud.domain.Solicitud;
import org.example.apprrhh.solicitud.domain.SolicitudRepository;
import org.example.apprrhh.solicitud.infrastructure.SolicitudException;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SolicitudService {

    private final SolicitudRepository repository;
    private final EmpleadoRepository empleadoRepo;
    private final SolicitudMapper mapper;
    private final ApplicationEventPublisher publisher;
    @Transactional
    public SolicitudDTO crear(SolicitudRequest request) {
        try {
            ValidationUtils.notNull(request, "La solicitud no puede ser nula");
            ValidationUtils.isTrue(request.motivo().length() <= 500, "Motivo demasiado largo");
        } catch (IllegalArgumentException e) {
            throw new SolicitudException(e.getMessage());
        }
        Empleado empleado = empleadoRepo.findById(request.idEmpleado())
                .orElseThrow(() -> new SolicitudException("Empleado no encontrado"));

        Solicitud entity = mapper.toEntity(request);
        entity.setEmpleado(empleado);
        return mapper.toDTO(repository.save(entity));
    }
    @Transactional
    public SolicitudDTO actualizar(Long id, SolicitudRequest request) {
        Solicitud existente = repository.findById(id)
                .orElseThrow(() -> new SolicitudException("Solicitud no encontrada"));

        mapper.updateFromRequest(request, existente);
        return mapper.toDTO(repository.save(existente));
    }
    @Transactional
    public void eliminar(Long id) {
        if(repository.findById(id).isEmpty()) {
            throw new SolicitudException("No existe solicitud con ID " + id);
        }
        repository.deleteById(id);
    }
    @Transactional(readOnly = true)
    public Page<SolicitudDTO> listarPorEmpleado(Long idEmpleado, Pageable pageable) {

        return repository.findByEmpleado(idEmpleado, pageable).map(mapper::toDTO);
    }
    @Transactional(readOnly = true)
    public Page<SolicitudDTO> listarPorEstado(EstadoSolicitud estado, Pageable pageable) {
        return repository.findByEstado(estado, pageable).map(mapper::toDTO);
    }
    @Transactional(readOnly = true)
    public List<Object[]> obtenerResumenPorTipo() {
        return repository.obtenerResumenPorTipo();
    }
    @Transactional(readOnly = true)
    public Page<SolicitudDTO> listar(Pageable pageable) {
        return repository.findAll(pageable).map(mapper::toDTO);
    }
    @Transactional(readOnly = true)
    public Page<SolicitudDTO> listarPorFechaSolicitudEntre(LocalDate desde, LocalDate hasta, Pageable pageable) {
        return repository.findByFechaSolicitudBetween(desde, hasta, pageable).map(mapper::toDTO);
    }
    @Transactional(readOnly = true)
    public Page<SolicitudDTO> listarPorEmpleadoYEstado(Long idEmpleado, EstadoSolicitud estado, Pageable pageable) {
        return repository.findByEmpleadoAndEstado(idEmpleado, estado, pageable).map(mapper::toDTO);
    }
    @Transactional(readOnly = true)
    public List<EstadisticaEstadoDTO> obtenerEstadisticasPorEstado() {
        return repository.countByEstado();
    }
    @Transactional
    public SolicitudDTO actualizarEstado(Long idSolicitud, String nuevoEstado) {
        var solicitud = repository.findById(idSolicitud)
                .orElseThrow(() -> new SolicitudException("Solicitud no encontrada"));

        solicitud.setEstado(EstadoSolicitud.valueOf(nuevoEstado));
        repository.save(solicitud);


        // Publicar evento en vez de enviar directo
        publisher.publishEvent(new SolicitudEstadoEvent(
                solicitud.getEmpleado().getIdEmpleado(),
                solicitud.getIdSolicitud(),
                solicitud.getEstado()
        ));

        return mapper.toDTO(solicitud);
    }
}