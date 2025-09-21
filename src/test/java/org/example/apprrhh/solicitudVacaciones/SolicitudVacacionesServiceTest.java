package org.example.apprrhh.solicitudVacaciones;

import org.example.apprrhh.empleado.domain.Empleado;
import org.example.apprrhh.empleado.domain.EmpleadoRepository;
import org.example.apprrhh.feriado.domain.FeriadoRepository;
import org.example.apprrhh.notificacion.application.event.SolicitudVacacionesEstadoEvent;
import org.example.apprrhh.solicitudVacaciones.application.SolicitudVacacionesService;
import org.example.apprrhh.solicitudVacaciones.application.dto.SolicitudVacacionesDTO;
import org.example.apprrhh.solicitudVacaciones.application.dto.SolicitudVacacionesRequest;
import org.example.apprrhh.solicitudVacaciones.application.mapper.SolicitudVacacionesMapper;
import org.example.apprrhh.solicitudVacaciones.domain.SolicitudVacaciones;
import org.example.apprrhh.solicitudVacaciones.domain.SolicitudVacacionesRepository;
import org.example.apprrhh.solicitudVacaciones.infrastructure.SolicitudVacacionesException;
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
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class SolicitudVacacionesServiceTest {
    @Mock
    private SolicitudVacacionesRepository repository;
    @Mock
    private EmpleadoRepository empleadoRepo;
    @Mock
    private SolicitudVacacionesMapper mapper;
    @Mock
    private FeriadoRepository feriadoRepository;
    @Mock
    private ApplicationEventPublisher publisher;
    @InjectMocks
    private SolicitudVacacionesService service;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testCrear_ok() {
        SolicitudVacacionesRequest request = mock(SolicitudVacacionesRequest.class);
        when(request.idEmpleado()).thenReturn(1L);
        when(request.desde()).thenReturn(LocalDate.of(2025, 1, 1));
        when(request.hasta()).thenReturn(LocalDate.of(2025, 1, 10));
        Empleado empleado = mock(Empleado.class, RETURNS_DEEP_STUBS);
        SolicitudVacaciones entity = mock(SolicitudVacaciones.class, RETURNS_DEEP_STUBS);
        SolicitudVacaciones saved = mock(SolicitudVacaciones.class, RETURNS_DEEP_STUBS);
        SolicitudVacacionesDTO dto = mock(SolicitudVacacionesDTO.class);
        when(empleadoRepo.findById(1L)).thenReturn(Optional.of(empleado));
        when(empleadoRepo.existsById(1L)).thenReturn(true);
        when(mapper.toEntity(request)).thenReturn(entity);
        when(entity.getEmpleado()).thenReturn(empleado);
        when(empleado.getSucursal().getPais()).thenReturn("PE");
        when(empleado.getSucursal().getIdSucursal()).thenReturn(1L);
        when(feriadoRepository.findAllList()).thenReturn(Collections.emptyList());
        when(repository.save(entity)).thenReturn(saved);
        when(mapper.toDTO(saved)).thenReturn(dto);
        SolicitudVacacionesDTO result = service.crear(request);
        assertEquals(dto, result);
        verify(entity).setDiasHabiles(anyInt());
        verify(publisher).publishEvent(any(SolicitudVacacionesEstadoEvent.class));
    }

    @Test
    void testCrear_empleadoNoExiste() {
        SolicitudVacacionesRequest request = mock(SolicitudVacacionesRequest.class);
        when(request.idEmpleado()).thenReturn(1L);
        when(request.desde()).thenReturn(LocalDate.of(2025, 1, 1));
        when(request.hasta()).thenReturn(LocalDate.of(2025, 1, 10));
        when(empleadoRepo.existsById(1L)).thenReturn(false);
        assertThrows(SolicitudVacacionesException.class, () -> service.crear(request));
    }

    @Test
    void testCrear_fechasInvalidas() {
        SolicitudVacacionesRequest request = mock(SolicitudVacacionesRequest.class);
        when(request.idEmpleado()).thenReturn(1L);
        when(request.desde()).thenReturn(LocalDate.of(2025, 1, 10));
        when(request.hasta()).thenReturn(LocalDate.of(2025, 1, 1));
        when(empleadoRepo.existsById(1L)).thenReturn(true);
        assertThrows(SolicitudVacacionesException.class, () -> service.crear(request));
    }

    @Test
    void testObtener_ok() {
        SolicitudVacaciones entity = mock(SolicitudVacaciones.class);
        SolicitudVacacionesDTO dto = mock(SolicitudVacacionesDTO.class);
        when(repository.findById(1L)).thenReturn(Optional.of(entity));
        when(mapper.toDTO(entity)).thenReturn(dto);
        SolicitudVacacionesDTO result = service.obtener(1L);
        assertEquals(dto, result);
    }

    @Test
    void testObtener_noExiste() {
        when(repository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(SolicitudVacacionesException.class, () -> service.obtener(1L));
    }

    @Test
    void testActualizar_ok() {
        SolicitudVacacionesRequest request = mock(SolicitudVacacionesRequest.class);
        when(request.idEmpleado()).thenReturn(1L);
        when(request.desde()).thenReturn(LocalDate.of(2025, 1, 1));
        when(request.hasta()).thenReturn(LocalDate.of(2025, 1, 10));
        SolicitudVacaciones existente = mock(SolicitudVacaciones.class, RETURNS_DEEP_STUBS);
        SolicitudVacaciones saved = mock(SolicitudVacaciones.class, RETURNS_DEEP_STUBS);
        SolicitudVacacionesDTO dto = mock(SolicitudVacacionesDTO.class);
        Empleado empleado = mock(Empleado.class, RETURNS_DEEP_STUBS);
        when(repository.findById(1L)).thenReturn(Optional.of(existente));
        when(existente.getEmpleado()).thenReturn(empleado);
        when(empleadoRepo.findById(1L)).thenReturn(Optional.of(empleado));
        when(empleadoRepo.existsById(1L)).thenReturn(true);
        when(empleado.getSucursal().getPais()).thenReturn("PE");
        when(empleado.getSucursal().getIdSucursal()).thenReturn(1L);
        when(feriadoRepository.findAllList()).thenReturn(Collections.emptyList());
        doNothing().when(mapper).updateFromRequest(request, existente);
        when(repository.save(existente)).thenReturn(saved);
        when(mapper.toDTO(saved)).thenReturn(dto);
        SolicitudVacacionesDTO result = service.actualizar(1L, request);
        assertEquals(dto, result);
        verify(existente).setDiasHabiles(anyInt());
    }

    @Test
    void testActualizar_noExiste() {
        SolicitudVacacionesRequest request = mock(SolicitudVacacionesRequest.class);
        when(repository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(SolicitudVacacionesException.class, () -> service.actualizar(1L, request));
    }

    @Test
    void testEliminar_ok() {
        SolicitudVacaciones entity = mock(SolicitudVacaciones.class);
        when(repository.findById(1L)).thenReturn(Optional.of(entity));
        doNothing().when(repository).deleteById(1L);
        service.eliminar(1L);
        verify(repository).deleteById(1L);
    }

    @Test
    void testEliminar_noExiste() {
        when(repository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(SolicitudVacacionesException.class, () -> service.eliminar(1L));
    }

    @Test
    void testListar() {
        Pageable pageable = mock(Pageable.class);
        SolicitudVacaciones entity = mock(SolicitudVacaciones.class);
        SolicitudVacacionesDTO dto = mock(SolicitudVacacionesDTO.class);
        Page<SolicitudVacaciones> page = new PageImpl<>(Collections.singletonList(entity));
        when(repository.findAll(pageable)).thenReturn(page);
        when(mapper.toDTO(entity)).thenReturn(dto);
        Page<SolicitudVacacionesDTO> result = service.listar(pageable);
        assertEquals(1, result.getTotalElements());
        assertEquals(dto, result.getContent().getFirst());
    }

    @Test
    void testListarPorEmpleado() {
        Pageable pageable = mock(Pageable.class);
        SolicitudVacaciones entity = mock(SolicitudVacaciones.class);
        SolicitudVacacionesDTO dto = mock(SolicitudVacacionesDTO.class);
        Page<SolicitudVacaciones> page = new PageImpl<>(Collections.singletonList(entity));
        when(repository.findByEmpleado(1L, pageable)).thenReturn(page);
        when(mapper.toDTO(entity)).thenReturn(dto);
        Page<SolicitudVacacionesDTO> result = service.listarPorEmpleado(1L, pageable);
        assertEquals(1, result.getTotalElements());
        assertEquals(dto, result.getContent().getFirst());
    }
}
