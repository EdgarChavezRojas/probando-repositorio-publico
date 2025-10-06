package org.example.apprrhh.empleado.application;

import org.example.apprrhh.empleado.application.dto.EmpleadoDTO;
import org.example.apprrhh.empleado.application.dto.EmpleadoRequest;
import org.example.apprrhh.empleado.application.mapper.EmpleadoMapper;
import org.example.apprrhh.empleado.domain.Empleado;
import org.example.apprrhh.empleado.domain.EmpleadoRepository;
import org.example.apprrhh.empleado.domain.EstadoEmpleado;
import org.example.apprrhh.empleado.infrastructure.EmpleadoException;
import org.example.apprrhh.notificacion.application.event.EmpleadoEstadoEvent;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class EmpleadoServiceTest {
    @Mock
    private EmpleadoRepository repository;
    @Mock
    private EmpleadoMapper mapper;
    @Mock
    private ApplicationEventPublisher publisher;
    @InjectMocks
    private EmpleadoService service;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void crear_deberiaCrearEmpleado() {
        EmpleadoRequest req = mock(EmpleadoRequest.class);
        Empleado empleado = mock(Empleado.class);
        Empleado saved = mock(Empleado.class);
        EmpleadoDTO dto = mock(EmpleadoDTO.class);
        when(req.nroDoc()).thenReturn("123");
        when(repository.findByNroDoc(eq("123"), any(Pageable.class))).thenReturn(Page.empty());
        when(mapper.toEntity(any(EmpleadoRequest.class))).thenReturn(empleado); // Cambio aquí
        when(repository.save(empleado)).thenReturn(saved);
        when(saved.getIdEmpleado()).thenReturn(1L);
        when(saved.getEstado()).thenReturn(EstadoEmpleado.VIGENTE);
        when(mapper.toDto(saved)).thenReturn(dto);
        EmpleadoDTO result = service.crear(req);
        assertEquals(dto, result);
        verify(publisher).publishEvent(any(EmpleadoEstadoEvent.class));
    }

    @Test
    void crear_deberiaLanzarExcepcionSiDocDuplicado() {
        EmpleadoRequest req = mock(EmpleadoRequest.class);
        when(req.nroDoc()).thenReturn("123");
        Page<Empleado> page = new PageImpl<>(List.of(mock(Empleado.class)));
        when(repository.findByNroDoc(eq("123"), any(Pageable.class))).thenReturn(page);
        EmpleadoException ex = assertThrows(EmpleadoException.class, () -> service.crear(req));
        assertTrue(ex.getMessage().contains("Ya existe un empleado"));
    }

    @Test
    void obtener_deberiaRetornarDTO() {
        Empleado empleado = mock(Empleado.class);
        EmpleadoDTO dto = mock(EmpleadoDTO.class);
        when(repository.findById(1L)).thenReturn(Optional.of(empleado));
        when(mapper.toDto(empleado)).thenReturn(dto);
        EmpleadoDTO result = service.obtener(1L);
        assertEquals(dto, result);
    }

    @Test
    void obtener_deberiaLanzarExcepcionSiNoExiste() {
        when(repository.findById(1L)).thenReturn(Optional.empty());
        EmpleadoException ex = assertThrows(EmpleadoException.class, () -> service.obtener(1L));
        assertTrue(ex.getMessage().contains("Empleado no encontrado"));
    }

    @Test
    void eliminar_deberiaEliminarEmpleado() {
        Empleado empleado = mock(Empleado.class);
        when(repository.findById(1L)).thenReturn(Optional.of(empleado));
        when(empleado.getEstado()).thenReturn(EstadoEmpleado.SUSPENDIDO);
        service.eliminar(1L);
        verify(repository).deleteById(1L);
    }

    @Test
    void eliminar_deberiaLanzarExcepcionSiVigente() {
        Empleado empleado = mock(Empleado.class);
        when(repository.findById(1L)).thenReturn(Optional.of(empleado));
        when(empleado.getEstado()).thenReturn(EstadoEmpleado.VIGENTE);
        EmpleadoException ex = assertThrows(EmpleadoException.class, () -> service.eliminar(1L));
        assertTrue(ex.getMessage().contains("No se puede eliminar un empleado vigente"));
    }

    @Test
    void activar_deberiaActivarEmpleado() {
        Empleado empleado = mock(Empleado.class);
        Empleado saved = mock(Empleado.class);
        EmpleadoDTO dto = mock(EmpleadoDTO.class);
        when(repository.findById(1L)).thenReturn(Optional.of(empleado));
        when(empleado.getEstado()).thenReturn(EstadoEmpleado.SUSPENDIDO);
        when(empleado.getIdEmpleado()).thenReturn(1L);
        when(repository.save(empleado)).thenReturn(saved);
        when(saved.getIdEmpleado()).thenReturn(1L);
        when(saved.getEstado()).thenReturn(EstadoEmpleado.VIGENTE);
        when(mapper.toDto(saved)).thenReturn(dto);
        EmpleadoDTO result = service.activar(1L);
        assertEquals(dto, result);
        verify(publisher).publishEvent(any(EmpleadoEstadoEvent.class));
    }

    @Test
    void activar_deberiaLanzarExcepcionSiRetirado() {
        Empleado empleado = mock(Empleado.class);
        when(repository.findById(1L)).thenReturn(Optional.of(empleado));
        when(empleado.getEstado()).thenReturn(EstadoEmpleado.RETIRADO);
        EmpleadoException ex = assertThrows(EmpleadoException.class, () -> service.activar(1L));
        assertTrue(ex.getMessage().contains("No se puede activar un empleado retirado"));
    }

    @Test
    void suspender_deberiaSuspenderEmpleado() {
        Empleado empleado = mock(Empleado.class);
        Empleado saved = mock(Empleado.class);
        EmpleadoDTO dto = mock(EmpleadoDTO.class);
        when(repository.findById(1L)).thenReturn(Optional.of(empleado));
        when(empleado.getEstado()).thenReturn(EstadoEmpleado.VIGENTE);
        when(empleado.getIdEmpleado()).thenReturn(1L);
        when(repository.save(empleado)).thenReturn(saved);
        when(saved.getIdEmpleado()).thenReturn(1L);
        when(saved.getEstado()).thenReturn(EstadoEmpleado.SUSPENDIDO);
        when(mapper.toDto(saved)).thenReturn(dto);
        EmpleadoDTO result = service.suspender(1L);
        assertEquals(dto, result);
        verify(publisher).publishEvent(any(EmpleadoEstadoEvent.class));
    }

    @Test
    void suspender_deberiaLanzarExcepcionSiNoVigente() {
        Empleado empleado = mock(Empleado.class);
        when(repository.findById(1L)).thenReturn(Optional.of(empleado));
        when(empleado.getEstado()).thenReturn(EstadoEmpleado.SUSPENDIDO);
        EmpleadoException ex = assertThrows(EmpleadoException.class, () -> service.suspender(1L));
        assertTrue(ex.getMessage().contains("Solo se puede suspender empleados vigentes"));
    }

    @Test
    void retirar_deberiaRetirarEmpleado() {
        Empleado empleado = mock(Empleado.class);
        Empleado saved = mock(Empleado.class);
        EmpleadoDTO dto = mock(EmpleadoDTO.class);
        when(repository.findById(1L)).thenReturn(Optional.of(empleado));
        when(empleado.getEstado()).thenReturn(EstadoEmpleado.SUSPENDIDO);
        when(empleado.getIdEmpleado()).thenReturn(1L);
        when(repository.save(empleado)).thenReturn(saved);
        when(saved.getIdEmpleado()).thenReturn(1L);
        when(saved.getEstado()).thenReturn(EstadoEmpleado.RETIRADO);
        when(mapper.toDto(saved)).thenReturn(dto);
        EmpleadoDTO result = service.retirar(1L);
        assertEquals(dto, result);
        verify(publisher).publishEvent(any(EmpleadoEstadoEvent.class));
    }

    @Test
    void retirar_deberiaLanzarExcepcionSiYaRetirado() {
        Empleado empleado = mock(Empleado.class);
        when(repository.findById(1L)).thenReturn(Optional.of(empleado));
        when(empleado.getEstado()).thenReturn(EstadoEmpleado.RETIRADO);
        EmpleadoException ex = assertThrows(EmpleadoException.class, () -> service.retirar(1L));
        assertTrue(ex.getMessage().contains("ya está retirado"));
    }

    @Test
    void buscarPorEstado_deberiaRetornarEmpleados() {
        Empleado empleado = mock(Empleado.class);
        EmpleadoDTO dto = mock(EmpleadoDTO.class);
        Page<Empleado> page = new PageImpl<>(List.of(empleado));
        when(repository.findByEstado(EstadoEmpleado.VIGENTE, Pageable.unpaged())).thenReturn(page);
        when(mapper.toDto(empleado)).thenReturn(dto);
        Page<EmpleadoDTO> result = service.buscarPorEstado(EstadoEmpleado.VIGENTE, Pageable.unpaged());
        assertEquals(1, result.getTotalElements());
        assertEquals(dto, result.getContent().getFirst());
    }

    @Test
    void buscarPorEstado_deberiaLanzarExcepcionSiVacio() {
        when(repository.findByEstado(EstadoEmpleado.VIGENTE, Pageable.unpaged())).thenReturn(Page.empty());
        EmpleadoException ex = assertThrows(EmpleadoException.class, () -> service.buscarPorEstado(EstadoEmpleado.VIGENTE, Pageable.unpaged()));
        assertTrue(ex.getMessage().contains("No se encontraron empleados"));
    }

    @Test
    void buscarPorEstado_deberiaLanzarExcepcionSiNulo() {
        EmpleadoException ex = assertThrows(EmpleadoException.class, () -> service.buscarPorEstado(null, Pageable.unpaged()));
        assertTrue(ex.getMessage().contains("no puede ser nulo"));
    }

    @Test
    void buscarPorDepartamento_deberiaRetornarEmpleados() {
        Empleado empleado = mock(Empleado.class);
        EmpleadoDTO dto = mock(EmpleadoDTO.class);
        Page<Empleado> page = new PageImpl<>(List.of(empleado));
        when(repository.findByDepartamentoNombreContainingIgnoreCase(eq("IT"), any(Pageable.class))).thenReturn(page);
        when(mapper.toDto(empleado)).thenReturn(dto);
        Page<EmpleadoDTO> result = service.buscarPorDepartamento("IT", Pageable.unpaged());
        assertEquals(1, result.getTotalElements());
        assertEquals(dto, result.getContent().getFirst());
    }

    @Test
    void buscarPorSucursal_deberiaRetornarEmpleados() {
        Empleado empleado = mock(Empleado.class);
        EmpleadoDTO dto = mock(EmpleadoDTO.class);
        Page<Empleado> page = new PageImpl<>(List.of(empleado));
        when(repository.findBySucursalNombreContainingIgnoreCase(eq("Central"), any(Pageable.class))).thenReturn(page);
        when(mapper.toDto(empleado)).thenReturn(dto);
        Page<EmpleadoDTO> result = service.buscarPorSucursal("Central", Pageable.unpaged());
        assertEquals(1, result.getTotalElements());
        assertEquals(dto, result.getContent().getFirst());
    }

    @Test
    void buscarPorNroDoc_deberiaRetornarEmpleados() {
        Empleado empleado = mock(Empleado.class);
        EmpleadoDTO dto = mock(EmpleadoDTO.class);
        Page<Empleado> page = new PageImpl<>(List.of(empleado));
        when(repository.findByNroDoc(eq("123"), any(Pageable.class))).thenReturn(page);
        when(mapper.toDto(empleado)).thenReturn(dto);
        Page<EmpleadoDTO> result = service.buscarPorNroDoc("123", Pageable.unpaged());
        assertEquals(1, result.getTotalElements());
        assertEquals(dto, result.getContent().getFirst());
    }
}
