package org.example.apprrhh.calendarioLaboral.application;

import org.example.apprrhh.calendarioLaboral.application.dto.CalendarioLaboralDTO;
import org.example.apprrhh.calendarioLaboral.application.dto.CalendarioLaboralRequest;
import org.example.apprrhh.calendarioLaboral.application.mapper.CalendarioLaboralMapper;
import org.example.apprrhh.calendarioLaboral.domain.CalendarioLaboral;
import org.example.apprrhh.calendarioLaboral.domain.CalendarioLaboralRepository;
import org.example.apprrhh.calendarioLaboral.infrastructure.CalendarioLaboralException;
import org.example.apprrhh.empleado.domain.Empleado;
import org.example.apprrhh.empleado.domain.EmpleadoRepository;
import org.example.apprrhh.empleado.domain.EstadoEmpleado;
import org.example.apprrhh.notificacion.application.event.CalendarioLaboralEvent;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import java.time.LocalDate;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CalendarioLaboralServiceTest {
    @Mock CalendarioLaboralRepository repo;
    @Mock CalendarioLaboralMapper mapper;
    @Mock ApplicationEventPublisher publisher;
    @Mock EmpleadoRepository empleadoRepo;
    @InjectMocks CalendarioLaboralService service;

    @Test
    void crearShouldSaveAndNotify() {
        CalendarioLaboralRequest req = mock(CalendarioLaboralRequest.class);
        CalendarioLaboral entity = mock(CalendarioLaboral.class);
        CalendarioLaboralDTO dto = mock(CalendarioLaboralDTO.class);
        Empleado empleado = mock(Empleado.class);
        when(req.vigenteDesde()).thenReturn(LocalDate.of(2025, 1, 1));
        when(req.vigenteHasta()).thenReturn(LocalDate.of(2025, 12, 31));
        when(req.nombre()).thenReturn("Calendario 2025");
        when(req.zonaHoraria()).thenReturn("America/La_Paz");
        when(mapper.toEntity(req)).thenReturn(entity);
        when(repo.save(entity)).thenReturn(entity);
        when(mapper.toDTO(entity)).thenReturn(dto);
        when(empleadoRepo.findByEstado(eq(EstadoEmpleado.VIGENTE), any(Pageable.class))).thenReturn(new PageImpl<>(List.of(empleado)));
        when(empleado.getIdEmpleado()).thenReturn(1L);
        CalendarioLaboralDTO result = service.crear(req);
        assertEquals(dto, result);
        verify(publisher).publishEvent(any(CalendarioLaboralEvent.class));
    }

    @Test
    void crearShouldThrowIfFechasInvalidas() {
        CalendarioLaboralRequest req = mock(CalendarioLaboralRequest.class);
        when(req.vigenteDesde()).thenReturn(LocalDate.of(2025, 12, 31));
        when(req.vigenteHasta()).thenReturn(LocalDate.of(2025, 1, 1));
        assertThrows(CalendarioLaboralException.class, () -> service.crear(req));
    }

    @Test
    void crearShouldThrowIfNombreInvalid() {
        CalendarioLaboralRequest req = mock(CalendarioLaboralRequest.class);
        assertThrows(CalendarioLaboralException.class, () -> service.crear(req));
    }

    @Test
    void crearShouldThrowIfZonaHorariaInvalid() {
        CalendarioLaboralRequest req = mock(CalendarioLaboralRequest.class, withSettings().lenient());
        when(req.nombre()).thenReturn("Calendario 2025"); // nombre válido para que llegue a validar zonaHoraria
        when(req.zonaHoraria()).thenReturn(null);
        assertThrows(CalendarioLaboralException.class, () -> service.crear(req));
    }

    @Test
    void listarVigentesShouldReturnPage() {
        Pageable pageable = PageRequest.of(0, 10);
        CalendarioLaboral entity = mock(CalendarioLaboral.class);
        CalendarioLaboralDTO dto = mock(CalendarioLaboralDTO.class);
        LocalDate hoy = LocalDate.now();
        when(entity.getVigenteDesde()).thenReturn(hoy.minusDays(1));
        when(entity.getVigenteHasta()).thenReturn(hoy.plusDays(1));
        when(repo.findAll(pageable)).thenReturn(new PageImpl<>(List.of(entity)));
        when(mapper.toDTO(entity)).thenReturn(dto);
        Page<CalendarioLaboralDTO> result = service.listarVigentes(pageable);
        assertEquals(1, result.getTotalElements());
        assertEquals(dto, result.getContent().getFirst());
    }

    @Test
    void closeCalendarioShouldUpdateAndNotify() {
        CalendarioLaboral entity = mock(CalendarioLaboral.class);
        Empleado empleado = mock(Empleado.class);
        when(repo.findById(1L)).thenReturn(Optional.of(entity));
        when(entity.getVigenteDesde()).thenReturn(LocalDate.of(2025, 1, 1));
        when(empleadoRepo.findByEstado(eq(EstadoEmpleado.VIGENTE), any(Pageable.class))).thenReturn(new PageImpl<>(List.of(empleado)));
        when(empleado.getIdEmpleado()).thenReturn(1L);
        when(entity.getNombre()).thenReturn("Calendario 2025");
        LocalDate fechaFin = LocalDate.of(2025, 12, 31);
        service.closeCalendario(1L, fechaFin);
        verify(entity).setVigenteHasta(fechaFin);
        verify(repo).save(entity);
        verify(publisher).publishEvent(any(CalendarioLaboralEvent.class));
    }

    @Test
    void closeCalendarioShouldThrowIfNotFound() {
        when(repo.findById(1L)).thenReturn(Optional.empty());
        assertThrows(CalendarioLaboralException.class, () -> service.closeCalendario(1L, LocalDate.now()));
    }

    @Test
    void closeCalendarioShouldThrowIfFechaFinInvalida() {
        CalendarioLaboral entity = mock(CalendarioLaboral.class);
        when(repo.findById(1L)).thenReturn(Optional.of(entity));
        when(entity.getVigenteDesde()).thenReturn(LocalDate.of(2025, 5, 1));
        LocalDate fechaFin = LocalDate.of(2025, 1, 1);
        assertThrows(CalendarioLaboralException.class, () -> service.closeCalendario(1L, fechaFin));
    }

    @Test
    void updateShouldUpdateAndNotify() {
        CalendarioLaboralRequest req = mock(CalendarioLaboralRequest.class);
        CalendarioLaboral entity = mock(CalendarioLaboral.class);
        CalendarioLaboralDTO dto = mock(CalendarioLaboralDTO.class);
        Empleado empleado = mock(Empleado.class);
        when(repo.findById(1L)).thenReturn(Optional.of(entity));
        when(mapper.toDTO(any())).thenReturn(dto);
        when(empleadoRepo.findByEstado(eq(EstadoEmpleado.VIGENTE), any(Pageable.class))).thenReturn(new PageImpl<>(List.of(empleado)));
        when(empleado.getIdEmpleado()).thenReturn(1L);
        when(entity.getNombre()).thenReturn("Calendario 2025");
        when(req.nombre()).thenReturn("Calendario 2025");
        when(req.zonaHoraria()).thenReturn("America/La_Paz");
        when(req.vigenteDesde()).thenReturn(LocalDate.of(2025, 1, 1));
        when(req.vigenteHasta()).thenReturn(LocalDate.of(2025, 12, 31));
        when(repo.save(any())).thenReturn(entity);
        CalendarioLaboralDTO result = service.update(1L, req);
        verify(entity).setNombre("Calendario 2025");
        verify(entity).setZonaHoraria("America/La_Paz");
        verify(entity).setVigenteDesde(LocalDate.of(2025, 1, 1));
        verify(entity).setVigenteHasta(LocalDate.of(2025, 12, 31));
        verify(repo).save(entity);
        verify(publisher).publishEvent(any(CalendarioLaboralEvent.class));
        assertEquals(dto, result);
    }

    @Test
    void updateShouldThrowIfNotFound() {
        CalendarioLaboralRequest req = mock(CalendarioLaboralRequest.class);
        when(repo.findById(1L)).thenReturn(Optional.empty());
        assertThrows(NoSuchElementException.class, () -> service.update(1L, req));
    }

    @Test
    void findVigentesShouldReturnPage() {
        Pageable pageable = PageRequest.of(0, 10);
        CalendarioLaboral entity = mock(CalendarioLaboral.class);
        CalendarioLaboralDTO dto = mock(CalendarioLaboralDTO.class);
        LocalDate desde = LocalDate.of(2025, 1, 1);
        LocalDate hasta = LocalDate.of(2025, 12, 31);
        Page<CalendarioLaboral> page = new PageImpl<>(List.of(entity));
        when(repo.findVigentes(desde, hasta, pageable)).thenReturn(page);
        when(mapper.toDTO(entity)).thenReturn(dto);
        Page<CalendarioLaboralDTO> result = service.findVigentes(desde, hasta, pageable);
        assertEquals(1, result.getTotalElements());
        assertEquals(dto, result.getContent().getFirst());
    }
}
