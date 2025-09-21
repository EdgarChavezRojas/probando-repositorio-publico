package org.example.apprrhh.excepcionHorario.application;

import org.example.apprrhh.empleado.domain.Empleado;
import org.example.apprrhh.empleado.domain.EmpleadoRepository;
import org.example.apprrhh.excepcionHorario.application.dto.ExcepcionHorarioDTO;
import org.example.apprrhh.excepcionHorario.application.dto.ExcepcionHorarioRequest;
import org.example.apprrhh.excepcionHorario.application.mapper.ExcepcionHorarioMapper;
import org.example.apprrhh.excepcionHorario.domain.ExcepcionHorario;
import org.example.apprrhh.excepcionHorario.domain.ExcepcionHorarioRepository;
import org.example.apprrhh.excepcionHorario.infrastructure.ExcepcionHorarioException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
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

class ExcepcionHorarioServiceTest {
    @Mock
    private ExcepcionHorarioRepository repository;
    @Mock
    private EmpleadoRepository empleadoRepository;
    @Mock
    private ExcepcionHorarioMapper mapper;
    @InjectMocks
    private ExcepcionHorarioService service;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        service = new ExcepcionHorarioService(repository, empleadoRepository, mapper);
    }

    @Test
    void crear_deberiaCrearExcepcionHorario() {
        ExcepcionHorarioRequest request = mock(ExcepcionHorarioRequest.class);
        when(request.idEmpleado()).thenReturn(1L);
        when(request.fecha()).thenReturn(LocalDate.of(2025, 9, 12));
        when(request.horaInicio()).thenReturn(LocalTime.of(8, 0));
        when(request.horaFin()).thenReturn(LocalTime.of(10, 0));
        when(request.motivo()).thenReturn("Motivo test");
        Empleado empleado = mock(Empleado.class);
        ExcepcionHorario entity = mock(ExcepcionHorario.class);
        ExcepcionHorarioDTO dto = mock(ExcepcionHorarioDTO.class);
        when(empleadoRepository.findById(1L)).thenReturn(Optional.of(empleado));
        when(mapper.toEntity(request)).thenReturn(entity);
        when(repository.save(entity)).thenReturn(entity);
        when(mapper.toDTO(entity)).thenReturn(dto);

        ExcepcionHorarioDTO result = service.crear(request);
        verify(entity).setEmpleado(empleado);
        verify(repository).save(entity);
        assertEquals(dto, result);
    }

    @Test
    void crear_deberiaLanzarExcepcionSiEmpleadoNoExiste() {
        ExcepcionHorarioRequest request = mock(ExcepcionHorarioRequest.class);
        when(request.idEmpleado()).thenReturn(99L);
        when(empleadoRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(ExcepcionHorarioException.class, () -> service.crear(request));
    }

    @Test
    void obtener_deberiaRetornarDTO() {
        ExcepcionHorario entity = mock(ExcepcionHorario.class);
        ExcepcionHorarioDTO dto = mock(ExcepcionHorarioDTO.class);
        when(repository.findById(1L)).thenReturn(Optional.of(entity));
        when(mapper.toDTO(entity)).thenReturn(dto);
        ExcepcionHorarioDTO result = service.obtener(1L);
        assertEquals(dto, result);
    }

    @Test
    void obtener_deberiaLanzarExcepcionSiNoExiste() {
        when(repository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(ExcepcionHorarioException.class, () -> service.obtener(1L));
    }

    @Test
    void listar_deberiaRetornarPagina() {
        Pageable pageable = PageRequest.of(0, 10);
        ExcepcionHorario entity = mock(ExcepcionHorario.class);
        ExcepcionHorarioDTO dto = mock(ExcepcionHorarioDTO.class);
        when(repository.findAll(pageable)).thenReturn(new PageImpl<>(List.of(entity)));
        when(mapper.toDTO(entity)).thenReturn(dto);
        Page<ExcepcionHorarioDTO> result = service.listar(pageable);
        assertEquals(1, result.getTotalElements());
        assertEquals(dto, result.getContent().getFirst());
    }

    @Test
    void update_deberiaActualizarExcepcionHorario() {
        ExcepcionHorarioRequest request = mock(ExcepcionHorarioRequest.class);
        when(request.idEmpleado()).thenReturn(1L);
        when(request.fecha()).thenReturn(LocalDate.of(2025, 9, 12));
        when(request.horaInicio()).thenReturn(LocalTime.of(8, 0));
        when(request.horaFin()).thenReturn(LocalTime.of(10, 0));
        when(request.motivo()).thenReturn("Motivo actualizado");
        ExcepcionHorario entity = mock(ExcepcionHorario.class);
        Empleado empleado = mock(Empleado.class);
        ExcepcionHorarioDTO dto = mock(ExcepcionHorarioDTO.class);
        when(repository.findById(1L)).thenReturn(Optional.of(entity));
        when(empleadoRepository.findById(1L)).thenReturn(Optional.of(empleado));
        when(repository.save(entity)).thenReturn(entity);
        when(mapper.toDTO(entity)).thenReturn(dto);

        ExcepcionHorarioDTO result = service.update(1L, request);
        verify(entity).setEmpleado(empleado);
        verify(entity).setFecha(request.fecha());
        verify(entity).setHoraInicio(request.horaInicio());
        verify(entity).setHoraFin(request.horaFin());
        verify(entity).setMotivo(request.motivo());
        verify(repository).save(entity);
        assertEquals(dto, result);
    }

    @Test
    void update_deberiaLanzarExcepcionSiNoExiste() {
        ExcepcionHorarioRequest request = mock(ExcepcionHorarioRequest.class);
        when(repository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(ExcepcionHorarioException.class, () -> service.update(1L, request));
    }

    @Test
    void update_deberiaLanzarExcepcionSiEmpleadoNoExiste() {
        ExcepcionHorarioRequest request = mock(ExcepcionHorarioRequest.class);
        ExcepcionHorario entity = mock(ExcepcionHorario.class);
        when(repository.findById(1L)).thenReturn(Optional.of(entity));
        when(request.idEmpleado()).thenReturn(99L);
        when(empleadoRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(ExcepcionHorarioException.class, () -> service.update(1L, request));
    }

    @Test
    void eliminar_deberiaEliminarExcepcionHorario() {
        ExcepcionHorario entity = mock(ExcepcionHorario.class);
        when(repository.findById(1L)).thenReturn(Optional.of(entity));
        service.eliminar(1L);
        verify(repository).deleteById(1L);
    }

    @Test
    void eliminar_deberiaLanzarExcepcionSiNoExiste() {
        when(repository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(ExcepcionHorarioException.class, () -> service.eliminar(1L));
    }

    @Test
    void crear_deberiaValidarHoras() {
        ExcepcionHorarioRequest request = mock(ExcepcionHorarioRequest.class);
        when(request.horaInicio()).thenReturn(LocalTime.of(10, 0));
        when(request.horaFin()).thenReturn(LocalTime.of(8, 0));
        when(request.idEmpleado()).thenReturn(1L);
        assertThrows(ExcepcionHorarioException.class, () -> service.crear(request));
    }

    @Test
    void crear_deberiaValidarHorasAmbosPresentes() {
        ExcepcionHorarioRequest request = mock(ExcepcionHorarioRequest.class);
        when(request.horaInicio()).thenReturn(LocalTime.of(8, 0));
        when(request.horaFin()).thenReturn(null);
        when(request.idEmpleado()).thenReturn(1L);
        assertThrows(ExcepcionHorarioException.class, () -> service.crear(request));
    }
}

