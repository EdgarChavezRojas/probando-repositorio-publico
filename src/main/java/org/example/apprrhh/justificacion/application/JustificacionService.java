package org.example.apprrhh.justificacion.application;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.apprrhh.justificacion.application.dto.JustificacionDTO;
import org.example.apprrhh.justificacion.application.dto.JustificacionDecisionRequest;
import org.example.apprrhh.justificacion.application.dto.JustificacionRequest;
import org.example.apprrhh.justificacion.application.mapper.JustificacionMapper;
import org.example.apprrhh.justificacion.domain.EstadoJustificacion;
import org.example.apprrhh.justificacion.domain.Justificacion;
import org.example.apprrhh.justificacion.domain.JustificacionRepository;
import org.example.apprrhh.justificacion.domain.TipoJustificacion;
import org.example.apprrhh.justificacion.infrastructure.JustificacionBusinessException;
import org.example.apprrhh.notificacion.application.event.JustificacionEstadoEvent;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;


@Service
@RequiredArgsConstructor
public class JustificacionService {

    private final JustificacionRepository repository;
    private final JustificacionMapper mapper;
    private final ApplicationEventPublisher publisher;

    @Transactional
    public JustificacionDTO crear(@Valid JustificacionRequest request) {
        if (request.motivo().length() < 10) {
            throw new JustificacionBusinessException("El motivo debe tener al menos 10 caracteres");
        }

        Justificacion justificacion = mapper.toEntity(request);
        justificacion = repository.save(justificacion);
        // Evento estado inicial (PENDIENTE)
        publisher.publishEvent(new JustificacionEstadoEvent(
                justificacion.getEmpleado().getIdEmpleado(),
                justificacion.getIdJust(),
                justificacion.getEstado()
        ));
        return mapper.toDTO(justificacion);
    }

    @Transactional
    public JustificacionDTO decidir(Long id, @Valid JustificacionDecisionRequest request) {
        Justificacion entity = repository.findById(id)
                .orElseThrow(() -> new JustificacionBusinessException("Justificación no encontrada con id " + id));

        EstadoJustificacion nuevoEstado = EstadoJustificacion.valueOf(request.estado().toUpperCase());
        entity.setEstado(nuevoEstado);
        entity.setAprobadoPor(request.aprobadoPor());

        entity = repository.save(entity);
        // Publicar evento de cambio de estado
        publisher.publishEvent(new JustificacionEstadoEvent(
                entity.getEmpleado().getIdEmpleado(),
                entity.getIdJust(),
                entity.getEstado()
        ));
        return mapper.toDTO(entity);
    }

    @Transactional
    public void eliminar(Long id) {
        if (repository.findById(id).isEmpty()) {
            throw new JustificacionBusinessException("No existe la justificación con id " + id);
        }
        repository.deleteById(id);
    }

    @Transactional
    public JustificacionDTO actualizar(Long id, @Valid JustificacionRequest request) {
        Justificacion entity = repository.findById(id)
                .orElseThrow(() -> new JustificacionBusinessException("No existe la justificación con id " + id));

        entity.setTipo(TipoJustificacion.valueOf(request.tipo()));
        entity.setMotivo(request.motivo());
        entity.setEstado(EstadoJustificacion.PENDIENTE);

        entity = repository.save(entity);
        // Evento por reinicio a PENDIENTE
        publisher.publishEvent(new JustificacionEstadoEvent(
                entity.getEmpleado().getIdEmpleado(),
                entity.getIdJust(),
                entity.getEstado()
        ));
        return mapper.toDTO(entity);
    }

    @Transactional(Transactional.TxType.SUPPORTS)
    public Page<JustificacionDTO> listarPorEmpleado(Long idEmpleado, Pageable pageable) {
        return repository.findByEmpleado(idEmpleado, pageable).map(mapper::toDTO);
    }

    @Transactional(Transactional.TxType.SUPPORTS)
    public Page<JustificacionDTO> listarPorEstado(String estado, Pageable pageable) {
        EstadoJustificacion e = EstadoJustificacion.valueOf(estado.toUpperCase());
        return repository.findByEstado(e, pageable).map(mapper::toDTO);
    }
    @Transactional(Transactional.TxType.SUPPORTS)
    public Page<JustificacionDTO> obtenerPorEmpleadoYEstado(Long idEmpleado, EstadoJustificacion estado, Pageable pageable) {
        if (idEmpleado == null || estado == null) {
            throw new JustificacionBusinessException("Empleado y estado no pueden ser nulos");
        }

        return repository.findByEmpleadoAndEstado(idEmpleado, estado, pageable)
                .map(mapper::toDTO);
    }
    @Transactional(Transactional.TxType.SUPPORTS)
    public Page<JustificacionDTO> listar(Pageable pageable) {
        return repository.findAll(pageable).map(mapper::toDTO);
    }
}