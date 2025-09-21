package org.example.apprrhh.egresoEmpleado.application;

import org.example.apprrhh.egresoEmpleado.application.dto.EgresoEmpleadoDTO;
import org.example.apprrhh.egresoEmpleado.application.dto.EgresoEmpleadoRequest;
import org.example.apprrhh.egresoEmpleado.application.mapper.EgresoEmpleadoMapper;
import org.example.apprrhh.egresoEmpleado.domain.EgresoEmpleado;
import org.example.apprrhh.egresoEmpleado.domain.EgresoEmpleadoRepository;
import org.example.apprrhh.egresoEmpleado.infrastructure.EgresoEmpleadoException;
import org.example.apprrhh.empleado.domain.Empleado;
import org.example.apprrhh.empleado.domain.EmpleadoRepository;
import org.example.apprrhh.puesto.domain.Puesto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class EgresoEmpleadoServiceTest {
    @Mock
    private EgresoEmpleadoRepository repository;
    @Mock
    private EgresoEmpleadoMapper mapper;
    @Mock
    private EmpleadoRepository empleadoRepository;
    @InjectMocks
    private EgresoEmpleadoService service;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void crear_deberiaCrearEgresoCorrectamente() {
        EgresoEmpleadoRequest request = mock(EgresoEmpleadoRequest.class);
        EgresoEmpleado entity = mock(EgresoEmpleado.class);
        EgresoEmpleado saved = mock(EgresoEmpleado.class);
        EgresoEmpleadoDTO dto = mock(EgresoEmpleadoDTO.class);
        when(request.monto()).thenReturn(BigDecimal.TEN);
        when(request.idEmpleado()).thenReturn(1L);
        when(request.idTipoEgreso()).thenReturn(2L);
        when(request.periodo()).thenReturn("2023-09");
        when(repository.existsByEmpleadoAndTipoAndPeriodo(1L, 2L, "2023-09")).thenReturn(false);
        Empleado empleado = mock(Empleado.class);
        Puesto puesto = mock(Puesto.class);
        when(empleadoRepository.findById(1L)).thenReturn(Optional.of(empleado));
        when(empleado.getPuesto()).thenReturn(puesto);
        when(puesto.getSalarioBase()).thenReturn(1000.0);
        when(mapper.toEntity(request)).thenReturn(entity);
        when(repository.save(entity)).thenReturn(saved);
        when(mapper.toDTO(saved)).thenReturn(dto);
        EgresoEmpleadoDTO result = service.crear(request);
        assertEquals(dto, result);
    }

    @Test
    void crear_deberiaLanzarExcepcionSiMontoInvalido() {
        EgresoEmpleadoRequest request = mock(EgresoEmpleadoRequest.class);
        when(request.monto()).thenReturn(BigDecimal.ZERO);
        EgresoEmpleadoException ex = assertThrows(EgresoEmpleadoException.class, () -> service.crear(request));
        assertTrue(ex.getMessage().contains("monto debe ser mayor"));
    }

    @Test
    void crear_deberiaLanzarExcepcionSiEgresoDuplicado() {
        EgresoEmpleadoRequest request = mock(EgresoEmpleadoRequest.class);
        when(request.monto()).thenReturn(BigDecimal.TEN);
        when(request.idEmpleado()).thenReturn(1L);
        when(request.idTipoEgreso()).thenReturn(2L);
        when(request.periodo()).thenReturn("2023-09");
        when(repository.existsByEmpleadoAndTipoAndPeriodo(1L, 2L, "2023-09")).thenReturn(true);
        EgresoEmpleadoException ex = assertThrows(EgresoEmpleadoException.class, () -> service.crear(request));
        assertTrue(ex.getMessage().contains("Ya existe un egreso"));
    }

    @Test
    void crear_deberiaLanzarExcepcionSiEmpleadoNoExiste() {
        EgresoEmpleadoRequest request = mock(EgresoEmpleadoRequest.class);
        when(request.monto()).thenReturn(BigDecimal.TEN);
        when(request.idEmpleado()).thenReturn(1L);
        when(request.idTipoEgreso()).thenReturn(2L);
        when(request.periodo()).thenReturn("2023-09");
        when(repository.existsByEmpleadoAndTipoAndPeriodo(1L, 2L, "2023-09")).thenReturn(false);
        when(empleadoRepository.findById(1L)).thenReturn(Optional.empty());
        EgresoEmpleadoException ex = assertThrows(EgresoEmpleadoException.class, () -> service.crear(request));
        assertTrue(ex.getMessage().contains("No existe empleado"));
    }

    @Test
    void crear_deberiaLanzarExcepcionSiMontoSuperaSalario() {
        EgresoEmpleadoRequest request = mock(EgresoEmpleadoRequest.class);
        when(request.monto()).thenReturn(BigDecimal.valueOf(2000));
        when(request.idEmpleado()).thenReturn(1L);
        when(request.idTipoEgreso()).thenReturn(2L);
        when(request.periodo()).thenReturn("2023-09");
        when(repository.existsByEmpleadoAndTipoAndPeriodo(1L, 2L, "2023-09")).thenReturn(false);
        Empleado empleado = mock(Empleado.class);
        Puesto puesto = mock(Puesto.class);
        when(empleadoRepository.findById(1L)).thenReturn(Optional.of(empleado));
        when(empleado.getPuesto()).thenReturn(puesto);
        when(puesto.getSalarioBase()).thenReturn(1000.0);
        EgresoEmpleadoException ex = assertThrows(EgresoEmpleadoException.class, () -> service.crear(request));
        assertTrue(ex.getMessage().contains("no puede superar el salario"));
    }

    @Test
    void actualizar_deberiaActualizarEgresoCorrectamente() {
        EgresoEmpleadoRequest request = mock(EgresoEmpleadoRequest.class);
        EgresoEmpleado existente = mock(EgresoEmpleado.class);
        EgresoEmpleado saved = mock(EgresoEmpleado.class);
        EgresoEmpleadoDTO dto = mock(EgresoEmpleadoDTO.class);
        when(request.monto()).thenReturn(BigDecimal.TEN);
        when(request.idEmpleado()).thenReturn(1L);
        when(request.idTipoEgreso()).thenReturn(2L);
        when(request.periodo()).thenReturn("2023-09");
        when(repository.existsByEmpleadoAndTipoAndPeriodo(1L, 2L, "2023-09")).thenReturn(false);
        Empleado empleado = mock(Empleado.class);
        Puesto puesto = mock(Puesto.class);
        when(empleadoRepository.findById(1L)).thenReturn(Optional.of(empleado));
        when(empleado.getPuesto()).thenReturn(puesto);
        when(puesto.getSalarioBase()).thenReturn(1000.0);
        when(repository.findById(1L)).thenReturn(Optional.of(existente));
        doNothing().when(mapper).updateFromRequest(request, existente);
        when(repository.save(existente)).thenReturn(saved);
        when(mapper.toDTO(saved)).thenReturn(dto);
        EgresoEmpleadoDTO result = service.actualizar(1L, request);
        assertEquals(dto, result);
    }

    @Test
    void actualizar_deberiaLanzarExcepcionSiNoExiste() {
        EgresoEmpleadoRequest request = mock(EgresoEmpleadoRequest.class);
        when(request.monto()).thenReturn(BigDecimal.TEN);
        when(request.idEmpleado()).thenReturn(1L);
        when(request.idTipoEgreso()).thenReturn(2L);
        when(request.periodo()).thenReturn("2023-09");
        when(repository.existsByEmpleadoAndTipoAndPeriodo(1L, 2L, "2023-09")).thenReturn(false);
        Empleado empleado = mock(Empleado.class);
        Puesto puesto = mock(Puesto.class);
        when(empleadoRepository.findById(1L)).thenReturn(Optional.of(empleado));
        when(empleado.getPuesto()).thenReturn(puesto);
        when(puesto.getSalarioBase()).thenReturn(1000.0);
        when(repository.findById(1L)).thenReturn(Optional.empty());
        EgresoEmpleadoException ex = assertThrows(EgresoEmpleadoException.class, () -> service.actualizar(1L, request));
        assertTrue(ex.getMessage().contains("No existe egreso"));
    }

    @Test
    void obtenerPorId_deberiaRetornarDTO() {
        EgresoEmpleado existente = mock(EgresoEmpleado.class);
        EgresoEmpleadoDTO dto = mock(EgresoEmpleadoDTO.class);
        when(repository.findById(1L)).thenReturn(Optional.of(existente));
        when(mapper.toDTO(existente)).thenReturn(dto);
        EgresoEmpleadoDTO result = service.obtenerPorId(1L);
        assertEquals(dto, result);
    }

    @Test
    void obtenerPorId_deberiaLanzarExcepcionSiNoExiste() {
        when(repository.findById(1L)).thenReturn(Optional.empty());
        EgresoEmpleadoException ex = assertThrows(EgresoEmpleadoException.class, () -> service.obtenerPorId(1L));
        assertTrue(ex.getMessage().contains("No existe egreso"));
    }

    @Test
    void eliminar_deberiaEliminarEgreso() {
        EgresoEmpleado existente = mock(EgresoEmpleado.class);
        when(repository.findById(1L)).thenReturn(Optional.of(existente));
        doNothing().when(repository).deleteById(1L);
        service.eliminar(1L);
        verify(repository).deleteById(1L);
    }

    @Test
    void eliminar_deberiaLanzarExcepcionSiNoExiste() {
        when(repository.findById(1L)).thenReturn(Optional.empty());
        EgresoEmpleadoException ex = assertThrows(EgresoEmpleadoException.class, () -> service.eliminar(1L));
        assertTrue(ex.getMessage().contains("No existe egreso"));
    }


}
