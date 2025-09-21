package org.example.apprrhh.calendarioLaboral.application;

import org.example.apprrhh.calendarioLaboral.domain.CalendarioLaboral;
import org.example.apprrhh.empleado.domain.Empleado;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.example.apprrhh.empleado.domain.EmpleadoRepository;
import org.example.apprrhh.empleado.domain.EstadoEmpleado;
import org.example.apprrhh.notificacion.application.event.CalendarioLaboralEvent;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import org.example.apprrhh.calendarioLaboral.application.dto.CalendarioLaboralDTO;
import org.example.apprrhh.calendarioLaboral.application.dto.CalendarioLaboralRequest;
import org.example.apprrhh.calendarioLaboral.application.mapper.CalendarioLaboralMapper;
import org.example.apprrhh.calendarioLaboral.domain.CalendarioLaboralRepository;
import org.example.apprrhh.calendarioLaboral.infrastructure.CalendarioLaboralException;
import org.springframework.stereotype.Service;
import org.example.apprrhh.shared.config.PaginationProperties;

import java.time.LocalDate;

import java.util.List;
import java.util.NoSuchElementException;

@Service
@RequiredArgsConstructor
public class CalendarioLaboralService {

    private final CalendarioLaboralRepository repo;
    private final CalendarioLaboralMapper mapper;
    private final ApplicationEventPublisher publisher;
    private final EmpleadoRepository empleadoRepo;
    private final PaginationProperties paginationProperties;

    @Transactional
    public CalendarioLaboralDTO crear(CalendarioLaboralRequest req) {
        validarCalendario(req);
        if (req.vigenteDesde().isAfter(req.vigenteHasta())) {
            throw new CalendarioLaboralException("La fecha de inicio no puede ser mayor que la de fin");
        }
        var entity = mapper.toEntity(req);
        entity = repo.save(entity);
        // Notificar a empleados vigentes en lotes
        CalendarioLaboral finalEntity = entity;
        int page = 0;
        Page<Empleado> empleados;
        do {
            empleados = empleadoRepo.findByEstado(EstadoEmpleado.VIGENTE, PageRequest.of(page, paginationProperties.getPageSizeEvents()));
            empleados.forEach(e ->
                publisher.publishEvent(new CalendarioLaboralEvent(
                        e.getIdEmpleado(),
                        "Calendario laboral vigente",
                        "Se publicó/actualizó el calendario: " + finalEntity.getNombre()
                ))
            );
            page++;
        } while (empleados.hasNext());
        return mapper.toDTO(entity);
    }

    @Transactional(readOnly = true)
    public Page<CalendarioLaboralDTO> listarVigentes(Pageable pageable) {
        LocalDate hoy = LocalDate.now();
        Page<CalendarioLaboral> page = repo.findAll(pageable);
        List<CalendarioLaboralDTO> filtered = page.getContent().stream()
            .filter(c -> (c.getVigenteDesde().isEqual(hoy) || c.getVigenteDesde().isBefore(hoy)) &&
                         (c.getVigenteHasta().isAfter(hoy) || c.getVigenteHasta().isEqual(hoy)))
            .map(mapper::toDTO)
            .toList();
        return new PageImpl<>(filtered, pageable, filtered.size());
    }

    @Transactional
    public void closeCalendario(Long id, LocalDate fechaFin) {
        var cal = repo.findById(id)
                .orElseThrow(() -> new CalendarioLaboralException("Calendario no encontrado"));
        if (fechaFin.isBefore(cal.getVigenteDesde())) {
            throw new CalendarioLaboralException("Fecha de cierre inválida");
        }
        cal.setVigenteHasta(fechaFin);
        repo.save(cal);
        // Notificar a empleados vigentes en lotes
        int page = 0;
        Page<org.example.apprrhh.empleado.domain.Empleado> empleados;
        do {
            empleados = empleadoRepo.findByEstado(EstadoEmpleado.VIGENTE, PageRequest.of(page, paginationProperties.getPageSizeEvents()));
            empleados.forEach(e ->
                publisher.publishEvent(new CalendarioLaboralEvent(
                        e.getIdEmpleado(),
                        "Calendario laboral cerrado",
                        "El calendario " + cal.getNombre() + " fue cerrado al " + fechaFin
                ))
            );
            page++;
        } while (empleados.hasNext());
    }
    @Transactional
    public CalendarioLaboralDTO update(Long id, CalendarioLaboralRequest request) {
        CalendarioLaboral existente = repo.findById(id)
                .orElseThrow(() -> new NoSuchElementException("No se encontró el calendario con el ID proporcionado."));
        existente.setNombre(request.nombre());
        existente.setZonaHoraria(request.zonaHoraria());
        existente.setVigenteDesde(request.vigenteDesde());
        existente.setVigenteHasta(request.vigenteHasta());
        existente = repo.save(existente);
        CalendarioLaboral finalExistente = existente;
        // Notificar a empleados vigentes en lotes
        int page = 0;
        Page<Empleado> empleados;
        do {
            empleados = empleadoRepo.findByEstado(EstadoEmpleado.VIGENTE, PageRequest.of(page, paginationProperties.getPageSizeEvents()));
            empleados.forEach(e ->
                publisher.publishEvent(new CalendarioLaboralEvent(
                        e.getIdEmpleado(),
                        "Calendario laboral actualizado",
                        "Se actualizó el calendario: " + finalExistente.getNombre()
                ))
            );
            page++;
        } while (empleados.hasNext());
        return mapper.toDTO(existente);
    }

    @Transactional(readOnly = true)
    public Page<CalendarioLaboralDTO> findVigentes(LocalDate desde, LocalDate hasta, Pageable pageable) {
        return repo.findVigentes(desde, hasta, pageable).map(
                mapper::toDTO
        );
    }
    private void validarCalendario(CalendarioLaboralRequest req) {
        if (req.vigenteDesde() == null || req.vigenteHasta() == null) {
            throw new CalendarioLaboralException("Las fechas de vigencia no pueden ser nulas");
        }
        if (req.vigenteHasta().isBefore(req.vigenteDesde())) {
            throw new CalendarioLaboralException("La fecha de fin no puede ser anterior a la de inicio");
        }
        if (req.nombre() == null || req.nombre().isBlank()) {
            throw new CalendarioLaboralException("El nombre del calendario es obligatorio");
        }
        if (req.zonaHoraria() == null || req.zonaHoraria().isBlank()) {
            throw new CalendarioLaboralException("Debe especificar una zona horaria");
        }
    }
}