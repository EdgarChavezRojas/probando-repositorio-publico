package org.example.apprrhh.solicitud;

import org.example.apprrhh.empleado.domain.Empleado;
import org.example.apprrhh.empleado.domain.EmpleadoRepository;
import org.example.apprrhh.notificacion.application.event.SolicitudEstadoEvent;
import org.example.apprrhh.solicitud.application.SolicitudService;
import org.example.apprrhh.solicitud.application.dto.EstadisticaEstadoDTO;
import org.example.apprrhh.solicitud.application.dto.SolicitudDTO;
import org.example.apprrhh.solicitud.application.dto.SolicitudRequest;
import org.example.apprrhh.solicitud.application.mapper.SolicitudMapper;
import org.example.apprrhh.solicitud.domain.EstadoSolicitud;
import org.example.apprrhh.solicitud.domain.Solicitud;
import org.example.apprrhh.solicitud.domain.SolicitudRepository;
import org.example.apprrhh.solicitud.infrastructure.SolicitudException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class SolicitudServiceTest {
    @Mock
    private SolicitudRepository repository;
    @Mock
    private EmpleadoRepository empleadoRepo;
    @Mock
    private SolicitudMapper mapper;
    @Mock
    private ApplicationEventPublisher publisher;
    @InjectMocks
    private SolicitudService service;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testCrear_ok() {
        SolicitudRequest request = mock(SolicitudRequest.class);
        when(request.idEmpleado()).thenReturn(1L);
        when(request.motivo()).thenReturn("Motivo válido");
        Empleado empleado = mock(Empleado.class);
        Solicitud entity = mock(Solicitud.class);
        Solicitud saved = mock(Solicitud.class);
        SolicitudDTO dto = mock(SolicitudDTO.class);
        when(empleadoRepo.findById(1L)).thenReturn(Optional.of(empleado));
        when(mapper.toEntity(request)).thenReturn(entity);
        when(repository.save(entity)).thenReturn(saved);
        when(mapper.toDTO(saved)).thenReturn(dto);
        SolicitudDTO result = service.crear(request);
        verify(entity).setEmpleado(empleado);
        assertEquals(dto, result);
    }

    @Test
    void testCrear_empleadoNoExiste() {
        SolicitudRequest request = mock(SolicitudRequest.class);
        when(request.idEmpleado()).thenReturn(1L);
        when(request.motivo()).thenReturn("Motivo válido");
        when(empleadoRepo.findById(1L)).thenReturn(Optional.empty());
        assertThrows(SolicitudException.class, () -> service.crear(request));
    }

    @Test
    void testCrear_motivoMuyLargo() {
        SolicitudRequest request = mock(SolicitudRequest.class);
        when(request.idEmpleado()).thenReturn(1L);
        when(request.motivo()).thenReturn("a".repeat(501));
        assertThrows(SolicitudException.class, () -> service.crear(request));
    }

    @Test
    void testActualizar_ok() {
        SolicitudRequest request = mock(SolicitudRequest.class);
        Solicitud existente = mock(Solicitud.class);
        Solicitud saved = mock(Solicitud.class);
        SolicitudDTO dto = mock(SolicitudDTO.class);
        when(repository.findById(1L)).thenReturn(Optional.of(existente));
        doNothing().when(mapper).updateFromRequest(request, existente);
        when(repository.save(existente)).thenReturn(saved);
        when(mapper.toDTO(saved)).thenReturn(dto);
        SolicitudDTO result = service.actualizar(1L, request);
        assertEquals(dto, result);
    }

    @Test
    void testActualizar_noExiste() {
        SolicitudRequest request = mock(SolicitudRequest.class);
        when(repository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(SolicitudException.class, () -> service.actualizar(1L, request));
    }

    @Test
    void testEliminar_ok() {
        Solicitud existente = mock(Solicitud.class);
        when(repository.findById(1L)).thenReturn(Optional.of(existente));
        doNothing().when(repository).deleteById(1L);
        service.eliminar(1L);
        verify(repository).deleteById(1L);
    }

    @Test
    void testEliminar_noExiste() {
        when(repository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(SolicitudException.class, () -> service.eliminar(1L));
    }

    @Test
    void testListarPorEmpleado() {
        Pageable pageable = mock(Pageable.class);
        Solicitud entity = mock(Solicitud.class);
        SolicitudDTO dto = mock(SolicitudDTO.class);
        Page<Solicitud> page = new PageImpl<>(Collections.singletonList(entity));
        when(repository.findByEmpleado(1L, pageable)).thenReturn(page);
        when(mapper.toDTO(entity)).thenReturn(dto);
        Page<SolicitudDTO> result = service.listarPorEmpleado(1L, pageable);
        assertEquals(1, result.getTotalElements());
        assertEquals(dto, result.getContent().getFirst());
    }

    @Test
    void testListarPorEstado() {
        Pageable pageable = mock(Pageable.class);
        Solicitud entity = mock(Solicitud.class);
        SolicitudDTO dto = mock(SolicitudDTO.class);
        Page<Solicitud> page = new PageImpl<>(Collections.singletonList(entity));
        when(repository.findByEstado(EstadoSolicitud.APROBADA, pageable)).thenReturn(page);
        when(mapper.toDTO(entity)).thenReturn(dto);
        Page<SolicitudDTO> result = service.listarPorEstado(EstadoSolicitud.APROBADA, pageable);
        assertEquals(1, result.getTotalElements());
        assertEquals(dto, result.getContent().getFirst());
    }

    @Test
    void testListar() {
        Pageable pageable = mock(Pageable.class);
        Solicitud entity = mock(Solicitud.class);
        SolicitudDTO dto = mock(SolicitudDTO.class);
        Page<Solicitud> page = new PageImpl<>(Collections.singletonList(entity));
        when(repository.findAll(pageable)).thenReturn(page);
        when(mapper.toDTO(entity)).thenReturn(dto);
        Page<SolicitudDTO> result = service.listar(pageable);
        assertEquals(1, result.getTotalElements());
        assertEquals(dto, result.getContent().getFirst());
    }

    @Test
    void testListarPorFechaSolicitudEntre() {
        Pageable pageable = mock(Pageable.class);
        Solicitud entity = mock(Solicitud.class);
        SolicitudDTO dto = mock(SolicitudDTO.class);
        Page<Solicitud> page = new PageImpl<>(Collections.singletonList(entity));
        when(repository.findByFechaSolicitudBetween(any(), any(), eq(pageable))).thenReturn(page);
        when(mapper.toDTO(entity)).thenReturn(dto);
        Page<SolicitudDTO> result = service.listarPorFechaSolicitudEntre(LocalDate.now(), LocalDate.now(), pageable);
        assertEquals(1, result.getTotalElements());
        assertEquals(dto, result.getContent().getFirst());
    }

    @Test
    void testListarPorEmpleadoYEstado() {
        Pageable pageable = mock(Pageable.class);
        Solicitud entity = mock(Solicitud.class);
        SolicitudDTO dto = mock(SolicitudDTO.class);
        Page<Solicitud> page = new PageImpl<>(Collections.singletonList(entity));
        when(repository.findByEmpleadoAndEstado(1L, EstadoSolicitud.APROBADA, pageable)).thenReturn(page);
        when(mapper.toDTO(entity)).thenReturn(dto);
        Page<SolicitudDTO> result = service.listarPorEmpleadoYEstado(1L, EstadoSolicitud.APROBADA, pageable);
        assertEquals(1, result.getTotalElements());
        assertEquals(dto, result.getContent().getFirst());
    }

    @Test
    void testObtenerEstadisticasPorEstado() {
        List<EstadisticaEstadoDTO> estadisticas = List.of(mock(EstadisticaEstadoDTO.class));
        when(repository.countByEstado()).thenReturn(estadisticas);
        List<EstadisticaEstadoDTO> result = service.obtenerEstadisticasPorEstado();
        assertEquals(estadisticas, result);
    }

    @Test
    void testActualizarEstado_ok() {
        Solicitud solicitud = mock(Solicitud.class);
        Empleado empleado = mock(Empleado.class);
        SolicitudDTO dto = mock(SolicitudDTO.class);
        when(repository.findById(1L)).thenReturn(Optional.of(solicitud));
        when(solicitud.getEmpleado()).thenReturn(empleado);
        when(empleado.getIdEmpleado()).thenReturn(2L);
        when(solicitud.getIdSolicitud()).thenReturn(1L);
        when(solicitud.getEstado()).thenReturn(EstadoSolicitud.APROBADA);
        when(mapper.toDTO(solicitud)).thenReturn(dto);
        when(repository.save(solicitud)).thenReturn(solicitud);
        SolicitudDTO result = service.actualizarEstado(1L, "APROBADA");
        verify(solicitud).setEstado(EstadoSolicitud.APROBADA);
        verify(publisher).publishEvent(any(SolicitudEstadoEvent.class));
        assertEquals(dto, result);
    }

    @Test
    void testActualizarEstado_noExiste() {
        when(repository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(SolicitudException.class, () -> service.actualizarEstado(1L, "APROBADA"));
    }
}

