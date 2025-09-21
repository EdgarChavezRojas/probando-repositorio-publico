package org.example.apprrhh.horarioEmpleado.application;

import org.example.apprrhh.calendarioLaboral.domain.CalendarioLaboral;
import org.example.apprrhh.calendarioLaboral.domain.CalendarioLaboralRepository;
import org.example.apprrhh.empleado.domain.Empleado;
import org.example.apprrhh.empleado.domain.EmpleadoRepository;
import org.example.apprrhh.horarioEmpleado.application.dto.HorarioEmpleadoDTO;
import org.example.apprrhh.horarioEmpleado.application.dto.HorarioEmpleadoRequest;
import org.example.apprrhh.horarioEmpleado.application.mapper.HorarioEmpleadoMapper;
import org.example.apprrhh.horarioEmpleado.domain.HorarioEmpleado;
import org.example.apprrhh.horarioEmpleado.domain.HorarioEmpleadoRepository;
import org.example.apprrhh.horarioEmpleado.infrastructure.HorarioEmpleadoException;
import org.example.apprrhh.reglaAsistencia.domain.ReglaAsistencia;
import org.example.apprrhh.reglaAsistencia.domain.ReglaAsistenciaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class HorarioEmpleadoServiceTest {
    @Mock
    private HorarioEmpleadoRepository repository;
    @Mock
    private EmpleadoRepository empleadoRepository;
    @Mock
    private CalendarioLaboralRepository calendarioRepository;
    @Mock
    private ReglaAsistenciaRepository reglaRepository;
    @Mock
    private HorarioEmpleadoMapper mapper;
    @InjectMocks
    private HorarioEmpleadoService service;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        service = new HorarioEmpleadoService(repository, empleadoRepository, calendarioRepository, reglaRepository, mapper);
    }

    @Test
    void crear_deberiaCrearHorarioEmpleado() {
        HorarioEmpleadoRequest request = mock(HorarioEmpleadoRequest.class);
        when(request.idEmpleado()).thenReturn(1L);
        when(request.idCal()).thenReturn(2L);
        when(request.idRegla()).thenReturn(3L);
        when(request.diaSemana()).thenReturn(1);
        when(request.horaInicio()).thenReturn(LocalTime.of(8, 0));
        when(request.horaFin()).thenReturn(LocalTime.of(17, 0));
        when(request.toleranciaMinOverride()).thenReturn(5);
        when(request.obligatorio()).thenReturn(true);
        Empleado empleado = mock(Empleado.class);
        CalendarioLaboral calendario = mock(CalendarioLaboral.class);
        ReglaAsistencia regla = mock(ReglaAsistencia.class);
        HorarioEmpleado entity = mock(HorarioEmpleado.class);
        HorarioEmpleadoDTO dto = mock(HorarioEmpleadoDTO.class);
        when(empleadoRepository.findById(1L)).thenReturn(Optional.of(empleado));
        when(calendarioRepository.findById(2L)).thenReturn(Optional.of(calendario));
        when(reglaRepository.findById(3L)).thenReturn(Optional.of(regla));
        when(mapper.toEntity(request)).thenReturn(entity);
        when(repository.save(entity)).thenReturn(entity);
        when(mapper.toDTO(entity)).thenReturn(dto);
        HorarioEmpleadoDTO result = service.crear(request);
        verify(entity).setEmpleado(empleado);
        verify(entity).setCalendarioLaboral(calendario);
        verify(entity).setReglaAsistencia(regla);
        verify(repository).save(entity);
        assertEquals(dto, result);
    }

    @Test
    void crear_deberiaLanzarExcepcionSiEmpleadoNoExiste() {
        HorarioEmpleadoRequest request = mock(HorarioEmpleadoRequest.class);
        when(request.idEmpleado()).thenReturn(99L);
        when(request.idCal()).thenReturn(2L);
        when(request.idRegla()).thenReturn(3L);
        when(request.diaSemana()).thenReturn(1);
        when(request.horaInicio()).thenReturn(LocalTime.of(8, 0));
        when(request.horaFin()).thenReturn(LocalTime.of(17, 0));
        when(request.toleranciaMinOverride()).thenReturn(5);
        when(request.obligatorio()).thenReturn(true);
        when(empleadoRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(HorarioEmpleadoException.class, () -> service.crear(request));
    }

    @Test
    void crear_deberiaLanzarExcepcionSiCalendarioNoExiste() {
        HorarioEmpleadoRequest request = mock(HorarioEmpleadoRequest.class);
        when(request.idEmpleado()).thenReturn(1L);
        when(request.idCal()).thenReturn(99L);
        when(request.idRegla()).thenReturn(3L);
        when(request.diaSemana()).thenReturn(1);
        when(request.horaInicio()).thenReturn(LocalTime.of(8, 0));
        when(request.horaFin()).thenReturn(LocalTime.of(17, 0));
        when(request.toleranciaMinOverride()).thenReturn(5);
        when(request.obligatorio()).thenReturn(true);
        Empleado empleado = mock(Empleado.class);
        when(empleadoRepository.findById(1L)).thenReturn(Optional.of(empleado));
        when(calendarioRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(HorarioEmpleadoException.class, () -> service.crear(request));
    }

    @Test
    void crear_deberiaLanzarExcepcionSiReglaNoExiste() {
        HorarioEmpleadoRequest request = mock(HorarioEmpleadoRequest.class);
        when(request.idEmpleado()).thenReturn(1L);
        when(request.idCal()).thenReturn(2L);
        when(request.idRegla()).thenReturn(99L);
        when(request.diaSemana()).thenReturn(1);
        when(request.horaInicio()).thenReturn(LocalTime.of(8, 0));
        when(request.horaFin()).thenReturn(LocalTime.of(17, 0));
        when(request.toleranciaMinOverride()).thenReturn(5);
        when(request.obligatorio()).thenReturn(true);
        Empleado empleado = mock(Empleado.class);
        CalendarioLaboral calendario = mock(CalendarioLaboral.class);
        when(empleadoRepository.findById(1L)).thenReturn(Optional.of(empleado));
        when(calendarioRepository.findById(2L)).thenReturn(Optional.of(calendario));
        when(reglaRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(HorarioEmpleadoException.class, () -> service.crear(request));
    }

    @Test
    void crear_deberiaValidarHoras() {
        HorarioEmpleadoRequest request = mock(HorarioEmpleadoRequest.class);
        when(request.horaInicio()).thenReturn(LocalTime.of(18, 0));
        when(request.horaFin()).thenReturn(LocalTime.of(8, 0));
        when(request.diaSemana()).thenReturn(1);
        when(request.toleranciaMinOverride()).thenReturn(5);
        when(request.obligatorio()).thenReturn(true);
        assertThrows(HorarioEmpleadoException.class, () -> service.crear(request));
    }

    @Test
    void crear_deberiaValidarDiaSemana() {
        HorarioEmpleadoRequest request = mock(HorarioEmpleadoRequest.class);
        when(request.horaInicio()).thenReturn(LocalTime.of(8, 0));
        when(request.horaFin()).thenReturn(LocalTime.of(17, 0));
        when(request.diaSemana()).thenReturn(7);
        when(request.toleranciaMinOverride()).thenReturn(5);
        when(request.obligatorio()).thenReturn(true);
        assertThrows(HorarioEmpleadoException.class, () -> service.crear(request));
    }

    @Test
    void crear_deberiaValidarTolerancia() {
        HorarioEmpleadoRequest request = mock(HorarioEmpleadoRequest.class);
        when(request.horaInicio()).thenReturn(LocalTime.of(8, 0));
        when(request.horaFin()).thenReturn(LocalTime.of(17, 0));
        when(request.diaSemana()).thenReturn(1);
        when(request.toleranciaMinOverride()).thenReturn(-1);
        when(request.obligatorio()).thenReturn(true);
        assertThrows(HorarioEmpleadoException.class, () -> service.crear(request));
    }

    @Test
    void obtener_deberiaRetornarDTO() {
        HorarioEmpleado entity = mock(HorarioEmpleado.class);
        HorarioEmpleadoDTO dto = mock(HorarioEmpleadoDTO.class);
        when(repository.findById(1L)).thenReturn(Optional.of(entity));
        when(mapper.toDTO(entity)).thenReturn(dto);
        HorarioEmpleadoDTO result = service.obtener(1L);
        assertEquals(dto, result);
    }

    @Test
    void obtener_deberiaLanzarExcepcionSiNoExiste() {
        when(repository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(HorarioEmpleadoException.class, () -> service.obtener(1L));
    }

    @Test
    void listar_deberiaRetornarPagina() {
        Pageable pageable = PageRequest.of(0, 10);
        HorarioEmpleado entity = mock(HorarioEmpleado.class);
        HorarioEmpleadoDTO dto = mock(HorarioEmpleadoDTO.class);
        when(repository.findAll(pageable)).thenReturn(new PageImpl<>(List.of(entity)));
        when(mapper.toDTO(entity)).thenReturn(dto);
        Page<HorarioEmpleadoDTO> result = service.listar(pageable);
        assertEquals(1, result.getTotalElements());
        assertEquals(dto, result.getContent().getFirst());
    }

    @Test
    void update_deberiaActualizarHorarioEmpleado() {
        HorarioEmpleadoRequest request = mock(HorarioEmpleadoRequest.class);
        when(request.idEmpleado()).thenReturn(1L);
        when(request.idCal()).thenReturn(2L);
        when(request.idRegla()).thenReturn(3L);
        when(request.diaSemana()).thenReturn(1);
        when(request.horaInicio()).thenReturn(LocalTime.of(8, 0));
        when(request.horaFin()).thenReturn(LocalTime.of(17, 0));
        when(request.toleranciaMinOverride()).thenReturn(5);
        when(request.obligatorio()).thenReturn(true);
        HorarioEmpleado entity = mock(HorarioEmpleado.class);
        Empleado empleado = mock(Empleado.class);
        CalendarioLaboral calendario = mock(CalendarioLaboral.class);
        ReglaAsistencia regla = mock(ReglaAsistencia.class);
        HorarioEmpleadoDTO dto = mock(HorarioEmpleadoDTO.class);
        when(repository.findById(1L)).thenReturn(Optional.of(entity));
        when(empleadoRepository.findById(1L)).thenReturn(Optional.of(empleado));
        when(calendarioRepository.findById(2L)).thenReturn(Optional.of(calendario));
        when(reglaRepository.findById(3L)).thenReturn(Optional.of(regla));
        when(repository.save(entity)).thenReturn(entity);
        when(mapper.toDTO(entity)).thenReturn(dto);
        HorarioEmpleadoDTO result = service.update(1L, request);
        verify(entity).setEmpleado(empleado);
        verify(entity).setCalendarioLaboral(calendario);
        verify(entity).setReglaAsistencia(regla);
        verify(entity).setDiaSemana(1);
        verify(entity).setHoraInicio(LocalTime.of(8, 0));
        verify(entity).setHoraFin(LocalTime.of(17, 0));
        verify(entity).setToleranciaMinOverride(5);
        verify(entity).setObligatorio(true);
        verify(repository).save(entity);
        assertEquals(dto, result);
    }

    @Test
    void update_deberiaLanzarExcepcionSiNoExiste() {
        HorarioEmpleadoRequest request = mock(HorarioEmpleadoRequest.class);
        when(repository.findById(1L)).thenReturn(Optional.empty());
        when(request.horaInicio()).thenReturn(LocalTime.of(8, 0));
        when(request.horaFin()).thenReturn(LocalTime.of(17, 0));
        when(request.diaSemana()).thenReturn(1);
        when(request.toleranciaMinOverride()).thenReturn(5);
        when(request.obligatorio()).thenReturn(true);
        assertThrows(HorarioEmpleadoException.class, () -> service.update(1L, request));
    }

    @Test
    void eliminar_deberiaEliminarHorarioEmpleado() {
        HorarioEmpleado entity = mock(HorarioEmpleado.class);
        when(repository.findById(1L)).thenReturn(Optional.of(entity));
        service.eliminar(1L);
        verify(repository).deleteById(1L);
    }

    @Test
    void eliminar_deberiaLanzarExcepcionSiNoExiste() {
        when(repository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(HorarioEmpleadoException.class, () -> service.eliminar(1L));
    }
}

