package org.example.apprrhh.ingresoEmpleado.application;

import org.example.apprrhh.ingresoEmpleado.application.dto.IngresoEmpleadoDTO;
import org.example.apprrhh.ingresoEmpleado.application.dto.IngresoEmpleadoRequest;
import org.example.apprrhh.ingresoEmpleado.application.mapper.IngresoEmpleadoMapper;
import org.example.apprrhh.ingresoEmpleado.domain.EstadoIngreso;
import org.example.apprrhh.ingresoEmpleado.domain.IngresoEmpleado;
import org.example.apprrhh.ingresoEmpleado.domain.IngresoEmpleadoRepository;
import org.example.apprrhh.ingresoEmpleado.infrastructure.IngresoEmpleadoException;
import org.example.apprrhh.notificacion.application.event.IngresoEmpleadoEstadoEvent;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class IngresoEmpleadoServiceTest {
    @Mock
    private IngresoEmpleadoRepository repository;
    @Mock
    private IngresoEmpleadoMapper mapper;
    @Mock
    private ApplicationEventPublisher publisher;
    @InjectMocks
    private IngresoEmpleadoService service;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        service = new IngresoEmpleadoService(repository, mapper, publisher);
    }

    @Test
    void crear_deberiaCrearIngreso() {
        IngresoEmpleadoRequest request = mock(IngresoEmpleadoRequest.class);
        when(request.monto()).thenReturn(BigDecimal.valueOf(100));
        when(request.cantidadHoras()).thenReturn(8);
        when(request.fecha()).thenReturn(LocalDate.of(2025, 9, 12));
        when(request.periodo()).thenReturn("2025-09");
        when(request.idEmpleado()).thenReturn(1L);
        when(request.idTipoIng()).thenReturn(2L);
        when(repository.findByEmpleado_IdEmpleadoAndPeriodoAndTipoIngreso_IdTipoIng(1L, "2025-09", 2L)).thenReturn(Optional.empty());
        IngresoEmpleado entity = mock(IngresoEmpleado.class);
        IngresoEmpleadoDTO dto = mock(IngresoEmpleadoDTO.class);
        when(mapper.toEntity(request)).thenReturn(entity);
        when(entity.getEmpleado()).thenReturn(mock(org.example.apprrhh.empleado.domain.Empleado.class));
        when(entity.getEmpleado().getIdEmpleado()).thenReturn(1L);
        when(entity.getIdIngreso()).thenReturn(10L);
        when(entity.getEstado()).thenReturn(EstadoIngreso.PENDIENTE);
        when(repository.save(entity)).thenReturn(entity);
        when(mapper.toDTO(entity)).thenReturn(dto);
        IngresoEmpleadoDTO result = service.crear(request);
        verify(repository).save(entity);
        verify(publisher).publishEvent(any(IngresoEmpleadoEstadoEvent.class));
        assertEquals(dto, result);
    }

    @Test
    void crear_deberiaLanzarExcepcionSiMontoNegativo() {
        IngresoEmpleadoRequest request = mock(IngresoEmpleadoRequest.class);
        when(request.monto()).thenReturn(BigDecimal.valueOf(-1));
        when(request.cantidadHoras()).thenReturn(8);
        when(request.fecha()).thenReturn(LocalDate.of(2025, 9, 12));
        when(request.periodo()).thenReturn("2025-09");
        when(request.idEmpleado()).thenReturn(1L);
        when(request.idTipoIng()).thenReturn(2L);
        assertThrows(IngresoEmpleadoException.class, () -> service.crear(request));
    }

    @Test
    void actualizar_deberiaActualizarIngreso() {
        IngresoEmpleadoRequest request = mock(IngresoEmpleadoRequest.class);
        IngresoEmpleado existente = mock(IngresoEmpleado.class);
        when(existente.getEstado()).thenReturn(EstadoIngreso.PENDIENTE);
        when(repository.findById(1L)).thenReturn(Optional.of(existente));
        when(request.monto()).thenReturn(BigDecimal.valueOf(100));
        when(request.cantidadHoras()).thenReturn(8);
        when(request.fecha()).thenReturn(LocalDate.of(2025, 9, 12));
        when(request.periodo()).thenReturn("2025-09");
        when(request.idEmpleado()).thenReturn(1L);
        when(request.idTipoIng()).thenReturn(2L);
        when(repository.findByEmpleado_IdEmpleadoAndPeriodoAndTipoIngreso_IdTipoIng(1L, "2025-09", 2L)).thenReturn(Optional.empty());
        IngresoEmpleadoDTO dto = mock(IngresoEmpleadoDTO.class);
        when(repository.save(existente)).thenReturn(existente);
        when(mapper.toDTO(existente)).thenReturn(dto);
        IngresoEmpleadoDTO result = service.actualizar(1L, request);
        verify(mapper).updateFromRequest(request, existente);
        verify(repository).save(existente);
        assertEquals(dto, result);
    }

    @Test
    void actualizar_deberiaLanzarExcepcionSiNoPendiente() {
        IngresoEmpleadoRequest request = mock(IngresoEmpleadoRequest.class);
        IngresoEmpleado existente = mock(IngresoEmpleado.class);
        when(existente.getEstado()).thenReturn(EstadoIngreso.APROBADO);
        when(repository.findById(1L)).thenReturn(Optional.of(existente));
        assertThrows(IngresoEmpleadoException.class, () -> service.actualizar(1L, request));
    }

    @Test
    void aprobar_deberiaAprobarIngreso() {
        IngresoEmpleado ingreso = mock(IngresoEmpleado.class);
        org.example.apprrhh.empleado.domain.Empleado empleado = mock(org.example.apprrhh.empleado.domain.Empleado.class);
        when(ingreso.getEstado()).thenReturn(EstadoIngreso.PENDIENTE);
        when(ingreso.getEmpleado()).thenReturn(empleado);
        when(empleado.getIdEmpleado()).thenReturn(1L);
        when(ingreso.getIdIngreso()).thenReturn(10L);
        when(repository.findById(1L)).thenReturn(Optional.of(ingreso));
        when(repository.save(ingreso)).thenReturn(ingreso);
        IngresoEmpleadoDTO dto = mock(IngresoEmpleadoDTO.class);
        when(mapper.toDTO(ingreso)).thenReturn(dto);
        IngresoEmpleadoDTO result = service.aprobar(1L, 2L);
        verify(ingreso).setEstado(EstadoIngreso.APROBADO);
        verify(repository).save(ingreso);
        verify(publisher).publishEvent(any(IngresoEmpleadoEstadoEvent.class));
        assertEquals(dto, result);
    }

    @Test
    void aprobar_deberiaLanzarExcepcionSiNoPendiente() {
        IngresoEmpleado ingreso = mock(IngresoEmpleado.class);
        when(ingreso.getEstado()).thenReturn(EstadoIngreso.APROBADO);
        when(repository.findById(1L)).thenReturn(Optional.of(ingreso));
        assertThrows(IngresoEmpleadoException.class, () -> service.aprobar(1L, 2L));
    }

    @Test
    void rechazar_deberiaRechazarIngreso() {
        IngresoEmpleado ingreso = mock(IngresoEmpleado.class);
        org.example.apprrhh.empleado.domain.Empleado empleado = mock(org.example.apprrhh.empleado.domain.Empleado.class);
        when(ingreso.getEstado()).thenReturn(EstadoIngreso.PENDIENTE);
        when(ingreso.getEmpleado()).thenReturn(empleado);
        when(empleado.getIdEmpleado()).thenReturn(1L);
        when(ingreso.getIdIngreso()).thenReturn(10L);
        when(repository.findById(1L)).thenReturn(Optional.of(ingreso));
        when(repository.save(ingreso)).thenReturn(ingreso);
        IngresoEmpleadoDTO dto = mock(IngresoEmpleadoDTO.class);
        when(mapper.toDTO(ingreso)).thenReturn(dto);
        IngresoEmpleadoDTO result = service.rechazar(1L, 2L);
        verify(ingreso).setEstado(EstadoIngreso.RECHAZADO);
        verify(repository).save(ingreso);
        verify(publisher).publishEvent(any(IngresoEmpleadoEstadoEvent.class));
        assertEquals(dto, result);
    }

    @Test
    void rechazar_deberiaLanzarExcepcionSiNoPendiente() {
        IngresoEmpleado ingreso = mock(IngresoEmpleado.class);
        when(ingreso.getEstado()).thenReturn(EstadoIngreso.APROBADO);
        when(repository.findById(1L)).thenReturn(Optional.of(ingreso));
        assertThrows(IngresoEmpleadoException.class, () -> service.rechazar(1L, 2L));
    }

    @Test
    void eliminar_deberiaEliminarIngreso() {
        IngresoEmpleado ingreso = mock(IngresoEmpleado.class);
        when(ingreso.getEstado()).thenReturn(EstadoIngreso.PENDIENTE);
        when(repository.findById(1L)).thenReturn(Optional.of(ingreso));
        service.eliminar(1L);
        verify(repository).deleteById(1L);
    }

    @Test
    void eliminar_deberiaLanzarExcepcionSiAprobado() {
        IngresoEmpleado ingreso = mock(IngresoEmpleado.class);
        when(ingreso.getEstado()).thenReturn(EstadoIngreso.APROBADO);
        when(repository.findById(1L)).thenReturn(Optional.of(ingreso));
        assertThrows(IngresoEmpleadoException.class, () -> service.eliminar(1L));
    }

    @Test
    void listar_deberiaRetornarPagina() {
        Pageable pageable = PageRequest.of(0, 10);
        IngresoEmpleado entity = mock(IngresoEmpleado.class);
        IngresoEmpleadoDTO dto = mock(IngresoEmpleadoDTO.class);
        when(repository.findAll(pageable)).thenReturn(new PageImpl<>(List.of(entity)));
        when(mapper.toDTO(entity)).thenReturn(dto);
        Page<IngresoEmpleadoDTO> result = service.listar(pageable);
        assertEquals(1, result.getTotalElements());
        assertEquals(dto, result.getContent().getFirst());
    }

    @Test
    void listarPorEmpleado_deberiaRetornarPagina() {
        Pageable pageable = PageRequest.of(0, 10);
        IngresoEmpleado entity = mock(IngresoEmpleado.class);
        IngresoEmpleadoDTO dto = mock(IngresoEmpleadoDTO.class);
        when(repository.findByEmpleado_IdEmpleado(1L, pageable)).thenReturn(new PageImpl<>(List.of(entity)));
        when(mapper.toDTO(entity)).thenReturn(dto);
        Page<IngresoEmpleadoDTO> result = service.listarPorEmpleado(1L, pageable);
        assertEquals(1, result.getTotalElements());
        assertEquals(dto, result.getContent().getFirst());
    }

    @Test
    void listarPorEmpleado_deberiaLanzarExcepcionSiIdInvalido() {
        Pageable pageable = PageRequest.of(0, 10);
        assertThrows(IngresoEmpleadoException.class, () -> service.listarPorEmpleado(0L, pageable));
    }

    @Test
    void listarPorPeriodo_deberiaRetornarPagina() {
        Pageable pageable = PageRequest.of(0, 10);
        IngresoEmpleado entity = mock(IngresoEmpleado.class);
        IngresoEmpleadoDTO dto = mock(IngresoEmpleadoDTO.class);
        when(repository.findByPeriodo("2025-09", pageable)).thenReturn(new PageImpl<>(List.of(entity)));
        when(mapper.toDTO(entity)).thenReturn(dto);
        Page<IngresoEmpleadoDTO> result = service.listarPorPeriodo("2025-09", pageable);
        assertEquals(1, result.getTotalElements());
        assertEquals(dto, result.getContent().getFirst());
    }

    @Test
    void listarPorPeriodo_deberiaLanzarExcepcionSiPeriodoInvalido() {
        Pageable pageable = PageRequest.of(0, 10);
        assertThrows(IngresoEmpleadoException.class, () -> service.listarPorPeriodo("2025-13", pageable));
    }

    @Test
    void obtenerPorEmpleadoPeriodoTipo_deberiaRetornarDTO() {
        IngresoEmpleado entity = mock(IngresoEmpleado.class);
        IngresoEmpleadoDTO dto = mock(IngresoEmpleadoDTO.class);
        when(repository.findByEmpleado_IdEmpleadoAndPeriodoAndTipoIngreso_IdTipoIng(1L, "2025-09", 2L)).thenReturn(Optional.of(entity));
        when(mapper.toDTO(entity)).thenReturn(dto);
        IngresoEmpleadoDTO result = service.obtenerPorEmpleadoPeriodoTipo(1L, "2025-09", 2L);
        assertEquals(dto, result);
    }

    @Test
    void obtenerPorEmpleadoPeriodoTipo_deberiaLanzarExcepcionSiParametrosInvalidos() {
        assertThrows(IngresoEmpleadoException.class, () -> service.obtenerPorEmpleadoPeriodoTipo(0L, "2025-09", 2L));
        assertThrows(IngresoEmpleadoException.class, () -> service.obtenerPorEmpleadoPeriodoTipo(1L, "2025-13", 2L));
        assertThrows(IngresoEmpleadoException.class, () -> service.obtenerPorEmpleadoPeriodoTipo(1L, "2025-09", 0L));
    }

    @Test
    void obtenerPorEmpleadoPeriodoTipo_deberiaLanzarExcepcionSiNoExiste() {
        when(repository.findByEmpleado_IdEmpleadoAndPeriodoAndTipoIngreso_IdTipoIng(1L, "2025-09", 2L)).thenReturn(Optional.empty());
        assertThrows(IngresoEmpleadoException.class, () -> service.obtenerPorEmpleadoPeriodoTipo(1L, "2025-09", 2L));
    }
}

