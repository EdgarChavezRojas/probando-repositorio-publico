package org.example.apprrhh.salidaEmpleado.application;

import lombok.RequiredArgsConstructor;
import org.example.apprrhh.auth.domain.UsuarioRepository;
import org.example.apprrhh.empleado.domain.EmpleadoRepository;
import org.example.apprrhh.notificacion.application.NotificacionService;
import org.example.apprrhh.notificacion.application.dto.EnviarNotificacionRequest;
import org.example.apprrhh.notificacion.domain.CanalNotificacion;
import org.example.apprrhh.salidaEmpleado.application.dto.ConsolidadoAutorizadorDTO;
import org.example.apprrhh.salidaEmpleado.application.dto.SalidaEmpleadoDTO;
import org.example.apprrhh.salidaEmpleado.application.dto.SalidaEmpleadoRequest;
import org.example.apprrhh.salidaEmpleado.application.mapper.SalidaEmpleadoMapper;
import org.example.apprrhh.salidaEmpleado.domain.SalidaEmpleado;
import org.example.apprrhh.salidaEmpleado.domain.SalidaEmpleadoRepository;
import org.example.apprrhh.salidaEmpleado.infrastructure.SalidaEmpleadoException;
import org.example.apprrhh.shared.infrastructure.ValidationUtils;
import org.example.apprrhh.tipoSalida.domain.TipoSalidaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class SalidaEmpleadoService {

    private final SalidaEmpleadoRepository repository;
    private final SalidaEmpleadoMapper mapper;
    private final EmpleadoRepository empleadoRepository;
    private final TipoSalidaRepository tipoSalidaRepository;
    private final UsuarioRepository usuarioRepository;
    private final NotificacionService notificacionService;


    @Transactional
    public SalidaEmpleadoDTO crear(SalidaEmpleadoRequest request) {
        validarRequest(request, null);

        SalidaEmpleado entity = mapper.toEntity(request);
        return getSalidaEmpleadoDTO(request, entity);
    }

    @Transactional
    public SalidaEmpleadoDTO actualizar(Long idSalida, SalidaEmpleadoRequest request) {
        validarRequest(request, idSalida);

        SalidaEmpleado existente = repository.findById(idSalida)
                .orElseThrow(() -> new SalidaEmpleadoException("No existe salida con ID " + idSalida));

        mapper.updateFromRequest(request, existente);
        return getSalidaEmpleadoDTO(request, existente);
    }

    @Transactional
    public SalidaEmpleadoDTO autorizar(Long idSalida, Long idUsuarioAutorizador) {
        var salida = repository.findById(idSalida)
                .orElseThrow(() -> new SalidaEmpleadoException("Salida no encontrada"));

        salida.setAutorizadoPor(usuarioRepository.findById(idUsuarioAutorizador).orElseThrow(
                () -> new SalidaEmpleadoException("Usuario autorizador no encontrado")
        ));
        repository.save(salida);

        // 🔔 Notificación
        notificacionService.enviar(new EnviarNotificacionRequest(
                salida.getEmpleado().getIdEmpleado(),
                CanalNotificacion.PUSH,
                "Salida autorizada",
                "Tu salida del día " + salida.getFecha() + " fue autorizada.",
                null
        ));

        return mapper.toDTO(salida);
    }

    @Transactional(readOnly = true)
    public Page<SalidaEmpleadoDTO> listar(Pageable pageable) {
        return repository.findAll(pageable).map(mapper::toDTO);
    }

    @Transactional(readOnly = true)
    public Page<SalidaEmpleadoDTO> buscarPorEmpleado(Long idEmpleado, Pageable pageable) {
        return repository.findByEmpleado(idEmpleado, pageable).map(mapper::toDTO);
    }

    @Transactional(readOnly = true)
    public Page<SalidaEmpleadoDTO> buscarPorPeriodo(LocalDate desde, LocalDate hasta, Pageable pageable) {
        return repository.findByPeriodo(desde, hasta, pageable).map(mapper::toDTO);
    }

    @Transactional(readOnly = true)
    public Page<SalidaEmpleadoDTO> buscarPorAutorizador(Long idUsuario, Pageable pageable) {
        return repository.findByAutorizador(idUsuario, pageable).map(mapper::toDTO);
    }
    @Transactional(readOnly = true)
    public Page<SalidaEmpleadoDTO> auditoriaAvanzada(Long idEmpleado, LocalDate desde,
                                                     LocalDate hasta, Long idTipoSalida,
                                                     Long autorizadoPor, Pageable pageable) {

        return (Page<SalidaEmpleadoDTO>) repository.findAll(pageable)
                .map(mapper::toDTO)
                .map(dto -> {
                    if (idEmpleado != null && !dto.idEmpleado().equals(idEmpleado)) return null;
                    if (idTipoSalida != null && !dto.idTipoSalida().equals(idTipoSalida)) return null;
                    if (autorizadoPor != null && !dto.autorizadoPorId().equals(autorizadoPor)) return null;
                    if (desde != null && dto.fecha().isBefore(desde)) return null;
                    if (hasta != null && dto.fecha().isAfter(hasta)) return null;
                    return dto;
                })
                .filter(Objects::nonNull);
    }
    @Transactional
    public void eliminar(Long id) {
        if (repository.findById(id).isEmpty()) {
            throw new SalidaEmpleadoException("No existe salida con ID " + id);
        }
        repository.deleteById(id);
    }
    @Transactional(readOnly = true)
    public Long contarSalidasEmpleado(Long idEmpleado, LocalDate desde, LocalDate hasta) {
        return repository.contarSalidasPorEmpleado(idEmpleado, desde, hasta);
    }
    private SalidaEmpleadoDTO getSalidaEmpleadoDTO(SalidaEmpleadoRequest request, SalidaEmpleado existente) {
        existente.setEmpleado(empleadoRepository.findById(request.idEmpleado())
                .orElseThrow(() -> new SalidaEmpleadoException("Empleado no encontrado")));
        existente.setTipoSalida(tipoSalidaRepository.findById(request.idTipoSalida())
                .orElseThrow(() -> new SalidaEmpleadoException("Tipo de salida no encontrado")));
        existente.setAutorizadoPor(usuarioRepository.findById(request.autorizadoPor())
                .orElseThrow(() -> new SalidaEmpleadoException("Usuario autorizador no encontrado")));

        return mapper.toDTO(repository.save(existente));
    }
    @Transactional(readOnly = true)
    public List<ConsolidadoAutorizadorDTO> consolidadoPorAutorizador(LocalDate desde, LocalDate hasta) {
        return repository.consolidadoPorAutorizador(desde, hasta)
                .stream()
                .map(obj -> new ConsolidadoAutorizadorDTO((Long) obj[0], (Long) obj[1]))
                .toList();
    }
    private void validarRequest(SalidaEmpleadoRequest request, Long idSalida) {
        try {
            ValidationUtils.validarFechaNoFutura(request.fecha(), "fecha");
        } catch (IllegalArgumentException e) {
            throw new SalidaEmpleadoException(e.getMessage());
        }
        if (request.horaFin().isBefore(request.horaInicio())) {
            throw new SalidaEmpleadoException("La hora de fin no puede ser menor que la de inicio");
        }
        Duration duracion = Duration.between(request.horaInicio(), request.horaFin());
        if (duracion.toHours() > 8) {
            throw new SalidaEmpleadoException("La salida no puede durar más de 8 horas");
        }
        Long solapamientos = repository.contarSolapamientos(
                request.idEmpleado(),
                request.fecha(),
                request.horaInicio(),
                request.horaFin(),
                idSalida
        );

        if (solapamientos != null && solapamientos > 0) {
            throw new SalidaEmpleadoException("El empleado ya tiene una salida que se solapa en ese horario");
        }
    }
}