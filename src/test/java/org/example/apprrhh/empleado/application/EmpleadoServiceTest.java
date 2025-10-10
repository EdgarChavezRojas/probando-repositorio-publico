package org.example.apprrhh.empleado.application;

import org.example.apprrhh.departamento.domain.Departamento;
import org.example.apprrhh.empleado.application.dto.EmpleadoDTO;
import org.example.apprrhh.empleado.application.dto.EmpleadoRequest;
import org.example.apprrhh.empleado.application.mapper.EmpleadoMapper;
import org.example.apprrhh.empleado.domain.Empleado;
import org.example.apprrhh.empleado.domain.EmpleadoRepository;
import org.example.apprrhh.empleado.domain.EstadoEmpleado;
import org.example.apprrhh.empleado.infrastructure.EmpleadoException;
import org.example.apprrhh.notificacion.application.event.EmpleadoEstadoEvent;
import org.example.apprrhh.puesto.domain.Puesto;
import org.example.apprrhh.sucursal.domain.Sucursal;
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
        // Mock de request con todos los valores obligatorios
        EmpleadoRequest req = mock(EmpleadoRequest.class);
        when(req.nroDoc()).thenReturn("123");
        when(req.tipoDoc()).thenReturn("DNI");
        when(req.fechaNac()).thenReturn(java.time.LocalDate.of(1990, 1, 1));
        when(req.fechaIngreso()).thenReturn(java.time.LocalDate.of(2020, 1, 1));
        when(req.idSucursal()).thenReturn(1L);
        when(req.idDepartamento()).thenReturn(1L);
        when(req.idPuesto()).thenReturn(1L);
        when(req.genero()).thenReturn("M");
        when(req.numeroTelefono()).thenReturn("999999999");

        // Mock de Empleado y dependencias
        Empleado empleado = mock(Empleado.class);
        when(empleado.getIdEmpleado()).thenReturn(1L);
        when(empleado.getSucursal()).thenReturn(mock(Sucursal.class));
        when(empleado.getDepartamento()).thenReturn(mock(Departamento.class));
        when(empleado.getPuesto()).thenReturn(mock(Puesto.class));
        when(empleado.getNroDoc()).thenReturn("123");
        when(empleado.getTipoDoc()).thenReturn("DNI");
        when(empleado.getFechaNac()).thenReturn(java.time.LocalDate.of(1990, 1, 1));
        when(empleado.getGenero()).thenReturn("M");
        when(empleado.getNumeroTelefono()).thenReturn("999999999");
        when(empleado.getFechaIngreso()).thenReturn(java.time.LocalDate.of(2020, 1, 1));

        // Mock del mapper: cualquier instancia de EmpleadoRequest retorna el mock empleado
        when(mapper.toEntity(any(EmpleadoRequest.class))).thenReturn(empleado);

        // Mock persistencia y DTO
        Empleado saved = mock(Empleado.class);
        when(repository.findByNroDoc(eq("123"), any(Pageable.class))).thenReturn(Page.empty());
        when(repository.save(any(Empleado.class))).thenReturn(saved);
        when(saved.getIdEmpleado()).thenReturn(1L);
        when(saved.getEstado()).thenReturn(EstadoEmpleado.VIGENTE);
        EmpleadoDTO dto = mock(EmpleadoDTO.class);
        when(mapper.toDto(saved)).thenReturn(dto);

        // Ejecutar y verificar
        EmpleadoDTO result = service.crear(req);
        assertEquals(dto, result);
        verify(publisher).publishEvent(any(EmpleadoEstadoEvent.class));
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
