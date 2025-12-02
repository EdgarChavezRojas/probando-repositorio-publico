package org.example.apprrhh.solicitudVacaciones.application;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.apprrhh.empleado.domain.EmpleadoRepository;
import org.example.apprrhh.feriado.domain.Feriado;
import org.example.apprrhh.feriado.domain.FeriadoRepository;
import org.example.apprrhh.notificacion.application.event.SolicitudVacacionesEstadoEvent;
import org.example.apprrhh.solicitudVacaciones.application.dto.SolicitudVacacionesDTO;
import org.example.apprrhh.solicitudVacaciones.application.dto.SolicitudVacacionesRequest;
import org.example.apprrhh.solicitudVacaciones.application.mapper.SolicitudVacacionesMapper;
import org.example.apprrhh.solicitudVacaciones.domain.SolicitudVacaciones;
import org.example.apprrhh.solicitudVacaciones.domain.SolicitudVacacionesRepository;
import org.example.apprrhh.solicitudVacaciones.infrastructure.SolicitudVacacionesException;
import org.example.apprrhh.shared.infrastructure.ValidationUtils;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class SolicitudVacacionesService {

    private final SolicitudVacacionesRepository repository;
    private final EmpleadoRepository empleadoRepo;
    private final SolicitudVacacionesMapper mapper;
    private final FeriadoRepository feriadoRepository;
    private final ApplicationEventPublisher publisher;

    @Transactional
    public SolicitudVacacionesDTO crear(SolicitudVacacionesRequest request) {
        validarRequest(request);

        SolicitudVacaciones entity = mapper.toEntity(request);
        entity.setEmpleado(empleadoRepo.findById(request.idEmpleado()).orElseThrow());


        String pais = entity.getEmpleado().getSucursal().getPais();
        Long idSucursal = entity.getEmpleado().getSucursal().getIdSucursal();

        entity.setDiasHabiles(calcularDiasHabiles(request.desde(), request.hasta(), pais, idSucursal));

        entity = repository.save(entity);
        // Publicar evento con estado actual
        publisher.publishEvent(new SolicitudVacacionesEstadoEvent(
                entity.getEmpleado().getIdEmpleado(),
                entity.getIdSolicitud(),
                entity.getEstado(),
                entity.getDesde() + " a " + entity.getHasta()
        ));
        return mapper.toDTO(entity);
    }

    @Transactional(readOnly = true)
    public SolicitudVacacionesDTO obtener(Long id) {
        return mapper.toDTO(repository.findById(id)
                .orElseThrow(() -> new SolicitudVacacionesException("No existe solicitud con ID " + id)));
    }

    @Transactional(readOnly = true)
    public Page<SolicitudVacacionesDTO> listar(Pageable pageable) {
        return repository.findAll(pageable).map(mapper::toDTO);
    }

    @Transactional(readOnly = true)
    public Page<SolicitudVacacionesDTO> listarPorEmpleado(Long idEmpleado, Pageable pageable) {
        return repository.findByEmpleado(idEmpleado, pageable).map(mapper::toDTO);
    }

    @Transactional
    public SolicitudVacacionesDTO actualizar(Long id, SolicitudVacacionesRequest request) {
        validarRequest(request);

        SolicitudVacaciones existente = repository.findById(id)
                .orElseThrow(() -> new SolicitudVacacionesException("No existe solicitud con ID " + id));

        var prevEstado = existente.getEstado();
        mapper.updateFromRequest(request, existente);
        // Asignar el empleado correcto
        existente.setEmpleado(empleadoRepo.findById(request.idEmpleado())
                .orElseThrow(() -> new SolicitudVacacionesException("Empleado no encontrado")));
        String pais = existente.getEmpleado().getSucursal().getPais();
        Long idSucursal = existente.getEmpleado().getSucursal().getIdSucursal();
        existente.setDiasHabiles(calcularDiasHabiles(request.desde(), request.hasta(), pais, idSucursal));

        existente = repository.save(existente);
        // Publicar solo si cambió el estado
        if (prevEstado != existente.getEstado()) {
            log.info("📢 [SERVICE] Publicando evento de cambio de estado - Solicitud: {}, Estado anterior: {}, Estado nuevo: {}", 
                    existente.getIdSolicitud(), prevEstado, existente.getEstado());
            
            SolicitudVacacionesEstadoEvent event = new SolicitudVacacionesEstadoEvent(
                    existente.getEmpleado().getIdEmpleado(),
                    existente.getIdSolicitud(),
                    existente.getEstado(),
                    existente.getDesde() + " a " + existente.getHasta()
            );
            
            publisher.publishEvent(event);
            log.info("✅ [SERVICE] Evento publicado exitosamente - Solicitud: {}, Empleado: {}, Estado: {}", 
                    event.idSolicitud(), event.idEmpleado(), event.estado());
        } else {
            log.debug("ℹ️ [SERVICE] El estado no cambió, no se publica evento - Solicitud: {}, Estado: {}", 
                    existente.getIdSolicitud(), existente.getEstado());
        }
        return mapper.toDTO(existente);
    }

    @Transactional
    public void eliminar(Long id) {
        if (repository.findById(id).isEmpty()) {
            throw new SolicitudVacacionesException("No existe solicitud con ID " + id);
        }
        repository.deleteById(id);
    }
    private int calcularDiasHabiles(LocalDate desde, LocalDate hasta, String pais, Long idSucursal) {
        // Obtener feriados de DB según país y/o sucursal
        List<Feriado> feriados = feriadoRepository.findAllList();

        return (int) desde.datesUntil(hasta.plusDays(1)) // stream de fechas
                .filter(fecha -> {
                    boolean esFinDeSemana = fecha.getDayOfWeek() == DayOfWeek.SATURDAY ||
                            fecha.getDayOfWeek() == DayOfWeek.SUNDAY;

                    boolean esFeriado = feriados.stream().anyMatch(f ->
                            f.getFecha().isEqual(fecha) &&
                                    ((f.getPais() != null && f.getPais().equalsIgnoreCase(pais)) ||
                                            (f.getSucursal() != null && f.getSucursal().getIdSucursal().equals(idSucursal)))
                    );

                    return !esFinDeSemana && !esFeriado;
                })
                .count();
    }
    private void validarRequest(SolicitudVacacionesRequest request) {
        try {
            ValidationUtils.validarId(request.idEmpleado(), "idEmpleado");
            ValidationUtils.validarRangoFechas(request.desde(), request.hasta());
        } catch (IllegalArgumentException e) {
            throw new SolicitudVacacionesException(e.getMessage());
        }
        if (!empleadoRepo.existsById(request.idEmpleado()))
            throw new SolicitudVacacionesException("Empleado no encontrado");
    }

}