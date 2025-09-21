package org.example.apprrhh.jornadaDiaria.application;

import org.example.apprrhh.empleado.domain.Empleado;
import org.example.apprrhh.empleado.domain.EmpleadoRepository;
import org.example.apprrhh.jornadaDiaria.application.dto.JornadaDiariaDTO;
import org.example.apprrhh.jornadaDiaria.application.mapper.JornadaDiariaMapper;
import org.example.apprrhh.jornadaDiaria.domain.EstadoJornada;
import org.example.apprrhh.jornadaDiaria.domain.JornadaDiaria;
import org.example.apprrhh.jornadaDiaria.domain.JornadaDiariaRepository;
import org.example.apprrhh.jornadaDiaria.infrastructure.JornadaDiariaBusinessException;
import org.example.apprrhh.marcacion.domain.Marcacion;
import org.example.apprrhh.marcacion.domain.MarcacionRepository;
import org.example.apprrhh.notificacion.application.event.JornadaEstadoEvent;
import org.example.apprrhh.reglaAsistencia.application.ReglaAsistenciaService;
import org.example.apprrhh.reglasHorasExtra.application.ReglaHorasExtraService;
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

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class JornadaDiariaServiceTest {
    @Mock
    private JornadaDiariaRepository repository;
    @Mock
    private EmpleadoRepository empleadoRepository;
    @Mock
    private MarcacionRepository marcacionRepository;
    @Mock
    private JornadaDiariaMapper mapper;
    @Mock
    private ApplicationEventPublisher publisher;
    @Mock
    private ReglaAsistenciaService reglaAsistenciaService;
    @Mock
    private ReglaHorasExtraService reglaHorasExtraService;
    @InjectMocks
    private JornadaDiariaService service;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        service = new JornadaDiariaService(repository, empleadoRepository, marcacionRepository, mapper, publisher, reglaAsistenciaService, reglaHorasExtraService);
    }

    @Test
    void delete_deberiaEliminarJornada() {
        JornadaDiaria entity = mock(JornadaDiaria.class);
        when(repository.findById(1L)).thenReturn(Optional.of(entity));
        service.delete(1L);
        verify(repository).deleteById(1L);
    }

    @Test
    void delete_deberiaLanzarExcepcionSiNoExiste() {
        when(repository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(JornadaDiariaBusinessException.class, () -> service.delete(1L));
    }

    @Test
    void calcularDesdeMarcaciones_deberiaCrearJornada() {
        Empleado empleado = mock(Empleado.class);
        when(empleadoRepository.findById(1L)).thenReturn(Optional.of(empleado));
        Marcacion m1 = mock(Marcacion.class);
        Marcacion m2 = mock(Marcacion.class);
        when(m1.getHora()).thenReturn(LocalTime.of(8, 0));
        when(m2.getHora()).thenReturn(LocalTime.of(17, 0));
        // Usar ArrayList para permitir sort()
        when(marcacionRepository.findByEmpleadoIdAndFecha(1L, LocalDate.of(2025, 9, 12))).thenReturn(new java.util.ArrayList<>(List.of(m1, m2)));
        when(reglaAsistenciaService.calcularMinutosTardanza(anyLong(), any(), any())).thenReturn(0);
        when(reglaHorasExtraService.obtenerMinutosExtra(anyInt(), anyLong())).thenReturn(0);
        JornadaDiaria entity = mock(JornadaDiaria.class);
        when(entity.getEmpleado()).thenReturn(empleado);
        when(entity.getFecha()).thenReturn(LocalDate.of(2025, 9, 12));
        JornadaDiariaDTO dto = mock(JornadaDiariaDTO.class);
        when(repository.save(any(JornadaDiaria.class))).thenReturn(entity);
        when(mapper.toDTO(entity)).thenReturn(dto);
        JornadaDiariaDTO result = service.calcularDesdeMarcaciones(1L, LocalDate.of(2025, 9, 12), 2L, 3L);
        verify(repository).save(any(JornadaDiaria.class));
        verify(publisher).publishEvent(any(JornadaEstadoEvent.class));
        assertEquals(dto, result);
    }

    @Test
    void calcularDesdeMarcaciones_deberiaLanzarExcepcionSiNoHayMarcaciones() {
        Empleado empleado = mock(Empleado.class);
        when(empleadoRepository.findById(1L)).thenReturn(Optional.of(empleado));
        when(marcacionRepository.findByEmpleadoIdAndFecha(1L, LocalDate.of(2025, 9, 12))).thenReturn(List.of());
        assertThrows(JornadaDiariaBusinessException.class, () -> service.calcularDesdeMarcaciones(1L, LocalDate.of(2025, 9, 12), 2L, 3L));
    }

    @Test
    void ajustar_deberiaAjustarJornada() {
        JornadaDiaria entity = mock(JornadaDiaria.class);
        Empleado empleado = mock(Empleado.class);
        when(entity.getEmpleado()).thenReturn(empleado);
        when(entity.getFecha()).thenReturn(LocalDate.of(2025, 9, 12));
        when(empleado.getIdEmpleado()).thenReturn(1L);
        when(repository.findById(1L)).thenReturn(Optional.of(entity));
        Marcacion m1 = mock(Marcacion.class);
        Marcacion m2 = mock(Marcacion.class);
        when(m1.getHora()).thenReturn(LocalTime.of(8, 0));
        when(m2.getHora()).thenReturn(LocalTime.of(17, 0));
        // Usar ArrayList para permitir sort()
        when(marcacionRepository.findByEmpleadoIdAndFecha(1L, LocalDate.of(2025, 9, 12))).thenReturn(new java.util.ArrayList<>(List.of(m1, m2)));
        when(reglaAsistenciaService.calcularMinutosTardanza(anyLong(), any(), any())).thenReturn(0);
        when(reglaHorasExtraService.obtenerMinutosExtra(anyInt(), anyLong())).thenReturn(0);
        JornadaDiariaDTO dto = mock(JornadaDiariaDTO.class);
        when(repository.save(entity)).thenReturn(entity);
        when(mapper.toDTO(entity)).thenReturn(dto);
        JornadaDiariaDTO result = service.ajustar(1L, 2L, 3L, "ajuste");
        verify(entity).setMinTrabajados(anyInt());
        verify(entity).setMinTarde(anyInt());
        verify(entity).setMinHextra(anyInt());
        verify(entity).setEstado(EstadoJornada.AJUSTADA);
        verify(entity).setObservacion("ajuste");
        verify(repository).save(entity);
        verify(publisher).publishEvent(any(JornadaEstadoEvent.class));
        assertEquals(dto, result);
    }

    @Test
    void ajustar_deberiaLanzarExcepcionSiNoExiste() {
        when(repository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(JornadaDiariaBusinessException.class, () -> service.ajustar(1L, 2L, 3L, "ajuste"));
    }

    @Test
    void findById_deberiaRetornarDTO() {
        JornadaDiaria entity = mock(JornadaDiaria.class);
        JornadaDiariaDTO dto = mock(JornadaDiariaDTO.class);
        when(repository.findById(1L)).thenReturn(Optional.of(entity));
        when(mapper.toDTO(entity)).thenReturn(dto);
        JornadaDiariaDTO result = service.findById(1L);
        assertEquals(dto, result);
    }

    @Test
    void findById_deberiaLanzarExcepcionSiNoExiste() {
        when(repository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(JornadaDiariaBusinessException.class, () -> service.findById(1L));
    }

    @Test
    void findAll_deberiaRetornarPagina() {
        Pageable pageable = PageRequest.of(0, 10);
        JornadaDiaria entity = mock(JornadaDiaria.class);
        JornadaDiariaDTO dto = mock(JornadaDiariaDTO.class);
        when(repository.findAll(pageable)).thenReturn(new PageImpl<>(List.of(entity)));
        when(mapper.toDTO(entity)).thenReturn(dto);
        Page<JornadaDiariaDTO> result = service.findAll(pageable);
        assertEquals(1, result.getTotalElements());
        assertEquals(dto, result.getContent().getFirst());
    }

    @Test
    void findByEmpleadoAndRango_deberiaRetornarPagina() {
        Pageable pageable = PageRequest.of(0, 10);
        JornadaDiaria entity = mock(JornadaDiaria.class);
        JornadaDiariaDTO dto = mock(JornadaDiariaDTO.class);
        when(repository.findByEmpleadoIdAndFechaBetween(1L, LocalDate.of(2025, 9, 1), LocalDate.of(2025, 9, 30), pageable)).thenReturn(new PageImpl<>(List.of(entity)));
        when(mapper.toDTO(entity)).thenReturn(dto);
        Page<JornadaDiariaDTO> result = service.findByEmpleadoAndRango(1L, LocalDate.of(2025, 9, 1), LocalDate.of(2025, 9, 30), pageable);
        assertEquals(1, result.getTotalElements());
        assertEquals(dto, result.getContent().getFirst());
    }
}
