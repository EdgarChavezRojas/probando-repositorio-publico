package org.example.apprrhh.permisoEspecial.application;

import org.example.apprrhh.empleado.domain.Empleado;
import org.example.apprrhh.empleado.domain.EmpleadoRepository;
import org.example.apprrhh.permisoEspecial.application.dto.PermisoEspecialDTO;
import org.example.apprrhh.permisoEspecial.application.dto.PermisoEspecialRequest;
import org.example.apprrhh.permisoEspecial.application.mapper.PermisoEspecialMapper;
import org.example.apprrhh.permisoEspecial.domain.PermisoEspecial;
import org.example.apprrhh.permisoEspecial.domain.PermisoEspecialRepository;
import org.example.apprrhh.permisoEspecial.infrastructure.PermisoEspecialException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PermisoEspecialServiceTest {
    @Mock PermisoEspecialRepository repository;
    @Mock EmpleadoRepository empleadoRepository;
    @Mock PermisoEspecialMapper mapper;
    PermisoEspecialService service;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        service = new PermisoEspecialService(repository, empleadoRepository, mapper);
    }

    @Test
    void create_deberiaCrearPermiso() {
        PermisoEspecialRequest req = mock(PermisoEspecialRequest.class);
        Empleado empleado = mock(Empleado.class);
        PermisoEspecial entity = mock(PermisoEspecial.class);
        PermisoEspecialDTO dto = mock(PermisoEspecialDTO.class);
        when(req.idEmpleado()).thenReturn(1L);
        when(req.desde()).thenReturn(LocalDate.of(2024, 1, 1));
        when(req.hasta()).thenReturn(LocalDate.of(2024, 1, 2));
        when(req.ventanaInicio()).thenReturn(LocalTime.of(8, 0));
        when(req.ventanaFin()).thenReturn(LocalTime.of(17, 0));
        when(req.diasSemana()).thenReturn(List.of(1,2,3));
        when(req.tipo()).thenReturn("ESPECIAL");
        when(req.goceHaberes()).thenReturn(true);
        when(req.aprobadoPor()).thenReturn(1L);
        when(empleadoRepository.findById(1L)).thenReturn(Optional.of(empleado));
        when(mapper.toEntity(req)).thenReturn(entity);
        when(mapper.toDTO(entity)).thenReturn(dto);
        when(repository.save(entity)).thenReturn(entity);
        PermisoEspecialDTO result = service.create(req);
        assertEquals(dto, result);
        verify(entity).setEmpleado(empleado);
        verify(repository).save(entity);
    }

    @Test
    void create_deberiaLanzarExcepcionSiEmpleadoNoExiste() {
        PermisoEspecialRequest req = mock(PermisoEspecialRequest.class);
        when(req.idEmpleado()).thenReturn(1L);
        when(req.desde()).thenReturn(LocalDate.of(2024, 1, 1));
        when(req.hasta()).thenReturn(LocalDate.of(2024, 1, 2));
        when(req.ventanaInicio()).thenReturn(LocalTime.of(8, 0));
        when(req.ventanaFin()).thenReturn(LocalTime.of(17, 0));
        when(req.diasSemana()).thenReturn(List.of(1,2,3));
        when(empleadoRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(PermisoEspecialException.class, () -> service.create(req));
    }

    @Test
    void create_deberiaLanzarExcepcionSiFechasInvalidas() {
        PermisoEspecialRequest req = mock(PermisoEspecialRequest.class);
        when(req.idEmpleado()).thenReturn(1L);
        when(req.desde()).thenReturn(LocalDate.of(2024, 1, 3));
        when(req.hasta()).thenReturn(LocalDate.of(2024, 1, 2));
        when(req.ventanaInicio()).thenReturn(LocalTime.of(8, 0));
        when(req.ventanaFin()).thenReturn(LocalTime.of(17, 0));
        when(req.diasSemana()).thenReturn(List.of(1,2,3));
        assertThrows(PermisoEspecialException.class, () -> service.create(req));
    }

    @Test
    void create_deberiaLanzarExcepcionSiVentanaInvalida() {
        PermisoEspecialRequest req = mock(PermisoEspecialRequest.class);
        when(req.idEmpleado()).thenReturn(1L);
        when(req.desde()).thenReturn(LocalDate.of(2024, 1, 1));
        when(req.hasta()).thenReturn(LocalDate.of(2024, 1, 2));
        when(req.ventanaInicio()).thenReturn(LocalTime.of(18, 0));
        when(req.ventanaFin()).thenReturn(LocalTime.of(17, 0));
        when(req.diasSemana()).thenReturn(List.of(1,2,3));
        assertThrows(PermisoEspecialException.class, () -> service.create(req));
    }

    @Test
    void create_deberiaLanzarExcepcionSiDiasSemanaInvalidos() {
        PermisoEspecialRequest req = mock(PermisoEspecialRequest.class);
        when(req.idEmpleado()).thenReturn(1L);
        when(req.desde()).thenReturn(LocalDate.of(2024, 1, 1));
        when(req.hasta()).thenReturn(LocalDate.of(2024, 1, 2));
        when(req.ventanaInicio()).thenReturn(LocalTime.of(8, 0));
        when(req.ventanaFin()).thenReturn(LocalTime.of(17, 0));
        when(req.diasSemana()).thenReturn(List.of(-1,2,3));
        assertThrows(PermisoEspecialException.class, () -> service.create(req));
    }

    @Test
    void update_deberiaActualizarPermiso() {
        PermisoEspecialRequest req = mock(PermisoEspecialRequest.class);
        PermisoEspecial entity = mock(PermisoEspecial.class);
        Empleado empleado = mock(Empleado.class);
        PermisoEspecialDTO dto = mock(PermisoEspecialDTO.class);
        when(req.idEmpleado()).thenReturn(1L);
        when(req.desde()).thenReturn(LocalDate.of(2024, 1, 1));
        when(req.hasta()).thenReturn(LocalDate.of(2024, 1, 2));
        when(req.ventanaInicio()).thenReturn(LocalTime.of(8, 0));
        when(req.ventanaFin()).thenReturn(LocalTime.of(17, 0));
        when(req.diasSemana()).thenReturn(List.of(1,2,3));
        when(req.tipo()).thenReturn("ESPECIAL");
        when(req.goceHaberes()).thenReturn(true);
        when(req.aprobadoPor()).thenReturn(2L);
        when(repository.findById(1L)).thenReturn(Optional.of(entity));
        when(empleadoRepository.findById(1L)).thenReturn(Optional.of(empleado));
        when(mapper.toDTO(entity)).thenReturn(dto);
        when(repository.save(entity)).thenReturn(entity);
        PermisoEspecialDTO result = service.update(1L, req);
        assertEquals(dto, result);
        verify(entity).setEmpleado(empleado);
        verify(entity).setTipo("ESPECIAL");
        verify(entity).setDesde(LocalDate.of(2024, 1, 1));
        verify(entity).setHasta(LocalDate.of(2024, 1, 2));
        verify(entity).setVentanaInicio(LocalTime.of(8, 0));
        verify(entity).setVentanaFin(LocalTime.of(17, 0));
        verify(entity).setDiasSemana(List.of(1,2,3));
        verify(entity).setGoceHaberes(true);
        verify(entity).setAprobadoPor(2L);
        verify(repository).save(entity);
    }

    @Test
    void update_deberiaLanzarExcepcionSiNoExiste() {
        PermisoEspecialRequest req = mock(PermisoEspecialRequest.class);
        when(req.idEmpleado()).thenReturn(1L);
        when(req.desde()).thenReturn(LocalDate.of(2024, 1, 1));
        when(req.hasta()).thenReturn(LocalDate.of(2024, 1, 2));
        when(req.ventanaInicio()).thenReturn(LocalTime.of(8, 0));
        when(req.ventanaFin()).thenReturn(LocalTime.of(17, 0));
        when(req.diasSemana()).thenReturn(List.of(1,2,3));
        when(repository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(PermisoEspecialException.class, () -> service.update(1L, req));
    }

    @Test
    void update_deberiaLanzarExcepcionSiEmpleadoNoExiste() {
        PermisoEspecialRequest req = mock(PermisoEspecialRequest.class);
        PermisoEspecial entity = mock(PermisoEspecial.class);
        when(req.idEmpleado()).thenReturn(1L);
        when(req.desde()).thenReturn(LocalDate.of(2024, 1, 1));
        when(req.hasta()).thenReturn(LocalDate.of(2024, 1, 2));
        when(req.ventanaInicio()).thenReturn(LocalTime.of(8, 0));
        when(req.ventanaFin()).thenReturn(LocalTime.of(17, 0));
        when(req.diasSemana()).thenReturn(List.of(1,2,3));
        when(repository.findById(1L)).thenReturn(Optional.of(entity));
        when(empleadoRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(PermisoEspecialException.class, () -> service.update(1L, req));
    }

    @Test
    void delete_deberiaEliminarPermiso() {
        PermisoEspecial entity = mock(PermisoEspecial.class);
        when(repository.findById(1L)).thenReturn(Optional.of(entity));
        doNothing().when(repository).deleteById(1L);
        service.delete(1L);
        verify(repository).deleteById(1L);
    }

    @Test
    void delete_deberiaLanzarExcepcionSiNoExiste() {
        when(repository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(PermisoEspecialException.class, () -> service.delete(1L));
    }

    @Test
    void findAll_deberiaRetornarPagina() {
        PermisoEspecial entity = mock(PermisoEspecial.class);
        PermisoEspecialDTO dto = mock(PermisoEspecialDTO.class);
        Pageable pageable = PageRequest.of(0, 10);
        Page<PermisoEspecial> page = new PageImpl<>(List.of(entity));
        when(repository.findAll(pageable)).thenReturn(page);
        when(mapper.toDTO(entity)).thenReturn(dto);
        Page<PermisoEspecialDTO> result = service.findAll(pageable);
        assertEquals(1, result.getTotalElements());
        assertEquals(dto, result.getContent().getFirst());
    }

    @Test
    void findById_deberiaRetornarPermiso() {
        PermisoEspecial entity = mock(PermisoEspecial.class);
        PermisoEspecialDTO dto = mock(PermisoEspecialDTO.class);
        when(repository.findById(1L)).thenReturn(Optional.of(entity));
        when(mapper.toDTO(entity)).thenReturn(dto);
        assertEquals(dto, service.findById(1L));
    }

    @Test
    void findById_deberiaLanzarExcepcionSiNoExiste() {
        when(repository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(PermisoEspecialException.class, () -> service.findById(1L));
    }

    @Test
    void findByEmpleado_deberiaRetornarPagina() {
        PermisoEspecial entity = mock(PermisoEspecial.class);
        PermisoEspecialDTO dto = mock(PermisoEspecialDTO.class);
        Pageable pageable = PageRequest.of(0, 10);
        Page<PermisoEspecial> page = new PageImpl<>(List.of(entity));
        when(repository.findByEmpleadoId(1L, pageable)).thenReturn(page);
        when(mapper.toDTO(entity)).thenReturn(dto);
        Page<PermisoEspecialDTO> result = service.findByEmpleado(1L, pageable);
        assertEquals(1, result.getTotalElements());
        assertEquals(dto, result.getContent().getFirst());
    }

    @Test
    void findByRangoFecha_deberiaRetornarPagina() {
        PermisoEspecial entity = mock(PermisoEspecial.class);
        PermisoEspecialDTO dto = mock(PermisoEspecialDTO.class);
        Pageable pageable = PageRequest.of(0, 10);
        Page<PermisoEspecial> page = new PageImpl<>(List.of(entity));
        when(repository.findByRangoFecha(LocalDate.of(2024,1,1), LocalDate.of(2024,1,2), pageable)).thenReturn(page);
        when(mapper.toDTO(entity)).thenReturn(dto);
        Page<PermisoEspecialDTO> result = service.findByRangoFecha(LocalDate.of(2024,1,1), LocalDate.of(2024,1,2), pageable);
        assertEquals(1, result.getTotalElements());
        assertEquals(dto, result.getContent().getFirst());
    }

    @Test
    void findByRangoFecha_deberiaLanzarExcepcionSiFechasInvalidas() {
        Pageable pageable = PageRequest.of(0, 10);
        assertThrows(PermisoEspecialException.class, () -> service.findByRangoFecha(LocalDate.of(2024,1,3), LocalDate.of(2024,1,2), pageable));
    }
}

