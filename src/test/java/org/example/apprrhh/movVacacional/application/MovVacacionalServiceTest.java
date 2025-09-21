package org.example.apprrhh.movVacacional.application;

import org.example.apprrhh.empleado.domain.Empleado;
import org.example.apprrhh.empleado.domain.EmpleadoRepository;
import org.example.apprrhh.movVacacional.application.dto.MovVacacionalDTO;
import org.example.apprrhh.movVacacional.application.dto.MovVacacionalRequest;
import org.example.apprrhh.movVacacional.application.mapper.MovVacacionalMapper;
import org.example.apprrhh.movVacacional.domain.MovVacacional;
import org.example.apprrhh.movVacacional.domain.MovVacacionalRepository;
import org.example.apprrhh.movVacacional.infrastructure.MovVacacionalException;
import org.example.apprrhh.politicaVacaciones.domain.PoliticaVacaciones;
import org.example.apprrhh.politicaVacaciones.domain.PoliticaVacacionesRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class MovVacacionalServiceTest {
    @Mock
    private MovVacacionalRepository repository;
    @Mock
    private EmpleadoRepository empleadoRepo;
    @Mock
    private PoliticaVacacionesRepository politicaRepo;
    @Mock
    private MovVacacionalMapper mapper;
    @InjectMocks
    private MovVacacionalService service;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void crear_deberiaCrearMovimiento() {
        MovVacacionalRequest request = mock(MovVacacionalRequest.class);
        when(request.dias()).thenReturn(5);
        when(request.fecha()).thenReturn(LocalDate.now());
        when(request.tipo()).thenReturn("GOCE");
        when(request.origen()).thenReturn("MANUAL");
        when(request.idEmpleado()).thenReturn(1L);
        when(request.idPolitica()).thenReturn(2L);
        Empleado empleado = mock(Empleado.class);
        PoliticaVacaciones politica = mock(PoliticaVacaciones.class);
        MovVacacional entity = mock(MovVacacional.class);
        MovVacacionalDTO dto = mock(MovVacacionalDTO.class);
        when(empleadoRepo.findById(1L)).thenReturn(Optional.of(empleado));
        when(politicaRepo.findById(2L)).thenReturn(Optional.of(politica));
        when(mapper.toEntity(request)).thenReturn(entity);
        when(repository.save(entity)).thenReturn(entity);
        when(mapper.toDTO(entity)).thenReturn(dto);

        MovVacacionalDTO result = service.crear(request);
        assertEquals(dto, result);
        verify(entity).setEmpleado(empleado);
        verify(entity).setPolitica(politica);
    }

    @Test
    void crear_deberiaLanzarExcepcionSiEmpleadoNoExiste() {
        MovVacacionalRequest request = mock(MovVacacionalRequest.class);
        when(request.dias()).thenReturn(5);
        when(request.fecha()).thenReturn(LocalDate.now());
        when(request.tipo()).thenReturn("GOCE");
        when(request.origen()).thenReturn("MANUAL");
        when(request.idEmpleado()).thenReturn(1L);
        when(empleadoRepo.findById(1L)).thenReturn(Optional.empty());
        assertThrows(MovVacacionalException.class, () -> service.crear(request));
    }

    @Test
    void crear_deberiaLanzarExcepcionSiPoliticaNoExiste() {
        MovVacacionalRequest request = mock(MovVacacionalRequest.class);
        when(request.dias()).thenReturn(5);
        when(request.fecha()).thenReturn(LocalDate.now());
        when(request.tipo()).thenReturn("GOCE");
        when(request.origen()).thenReturn("MANUAL");
        when(request.idEmpleado()).thenReturn(1L);
        when(request.idPolitica()).thenReturn(2L);
        Empleado empleado = mock(Empleado.class);
        when(empleadoRepo.findById(1L)).thenReturn(Optional.of(empleado));
        when(politicaRepo.findById(2L)).thenReturn(Optional.empty());
        assertThrows(MovVacacionalException.class, () -> service.crear(request));
    }

    @Test
    void crear_deberiaLanzarExcepcionSiDiasInvalidos() {
        MovVacacionalRequest request = mock(MovVacacionalRequest.class);
        when(request.dias()).thenReturn(0);
        when(request.fecha()).thenReturn(LocalDate.now());
        when(request.tipo()).thenReturn("GOCE");
        when(request.origen()).thenReturn("MANUAL");
        assertThrows(MovVacacionalException.class, () -> service.crear(request));
    }

    @Test
    void crear_deberiaLanzarExcepcionSiFechaFutura() {
        MovVacacionalRequest request = mock(MovVacacionalRequest.class);
        when(request.dias()).thenReturn(5);
        when(request.fecha()).thenReturn(LocalDate.now().plusDays(1));
        when(request.tipo()).thenReturn("GOCE");
        when(request.origen()).thenReturn("MANUAL");
        assertThrows(MovVacacionalException.class, () -> service.crear(request));
    }

    @Test
    void crear_deberiaLanzarExcepcionSiTipoNulo() {
        MovVacacionalRequest request = mock(MovVacacionalRequest.class);
        when(request.dias()).thenReturn(5);
        when(request.fecha()).thenReturn(LocalDate.now());
        when(request.tipo()).thenReturn(null);
        when(request.origen()).thenReturn("MANUAL");
        assertThrows(MovVacacionalException.class, () -> service.crear(request));
    }

    @Test
    void crear_deberiaLanzarExcepcionSiOrigenNulo() {
        MovVacacionalRequest request = mock(MovVacacionalRequest.class);
        when(request.dias()).thenReturn(5);
        when(request.fecha()).thenReturn(LocalDate.now());
        when(request.tipo()).thenReturn("GOCE");
        when(request.origen()).thenReturn(null);
        assertThrows(MovVacacionalException.class, () -> service.crear(request));
    }

    @Test
    void obtenerPorId_deberiaRetornarDTO() {
        MovVacacional entity = mock(MovVacacional.class);
        MovVacacionalDTO dto = mock(MovVacacionalDTO.class);
        when(repository.findById(1L)).thenReturn(Optional.of(entity));
        when(mapper.toDTO(entity)).thenReturn(dto);
        MovVacacionalDTO result = service.obtenerPorId(1L);
        assertEquals(dto, result);
    }

    @Test
    void obtenerPorId_deberiaLanzarExcepcionSiNoExiste() {
        when(repository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(MovVacacionalException.class, () -> service.obtenerPorId(1L));
    }

    @Test
    void listar_deberiaRetornarPagina() {
        Pageable pageable = mock(Pageable.class);
        MovVacacional entity = mock(MovVacacional.class);
        MovVacacionalDTO dto = mock(MovVacacionalDTO.class);
        when(repository.findAll(pageable)).thenReturn(new PageImpl<>(List.of(entity)));
        when(mapper.toDTO(entity)).thenReturn(dto);
        Page<MovVacacionalDTO> result = service.listar(pageable);
        assertEquals(1, result.getTotalElements());
        assertEquals(dto, result.getContent().getFirst());
    }

    @Test
    void actualizar_deberiaActualizarMovimiento() {
        MovVacacionalRequest request = mock(MovVacacionalRequest.class);
        when(request.dias()).thenReturn(5);
        when(request.fecha()).thenReturn(LocalDate.now());
        when(request.tipo()).thenReturn("GOCE");
        when(request.origen()).thenReturn("MANUAL");
        when(request.idEmpleado()).thenReturn(1L);
        when(request.idPolitica()).thenReturn(2L);
        MovVacacional existente = mock(MovVacacional.class);
        Empleado empleado = mock(Empleado.class);
        PoliticaVacaciones politica = mock(PoliticaVacaciones.class);
        MovVacacionalDTO dto = mock(MovVacacionalDTO.class);
        when(repository.findById(1L)).thenReturn(Optional.of(existente));
        when(empleadoRepo.findById(1L)).thenReturn(Optional.of(empleado));
        when(politicaRepo.findById(2L)).thenReturn(Optional.of(politica));
        when(repository.save(existente)).thenReturn(existente);
        when(mapper.toDTO(existente)).thenReturn(dto);

        MovVacacionalDTO result = service.actualizar(1L, request);
        assertEquals(dto, result);
        verify(mapper).updateFromRequest(request, existente);
        verify(existente).setEmpleado(empleado);
        verify(existente).setPolitica(politica);
    }

    @Test
    void actualizar_deberiaLanzarExcepcionSiNoExiste() {
        MovVacacionalRequest request = mock(MovVacacionalRequest.class);
        when(repository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(MovVacacionalException.class, () -> service.actualizar(1L, request));
    }

    @Test
    void eliminar_deberiaEliminar() {
        MovVacacional entity = mock(MovVacacional.class);
        when(repository.findById(1L)).thenReturn(Optional.of(entity));
        service.eliminar(1L);
        verify(repository).deleteById(1L);
    }

    @Test
    void eliminar_deberiaLanzarExcepcionSiNoExiste() {
        when(repository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(MovVacacionalException.class, () -> service.eliminar(1L));
    }

    @Test
    void filtrarPorFechas_deberiaRetornarPagina() {
        Pageable pageable = mock(Pageable.class);
        MovVacacional entity = mock(MovVacacional.class);
        MovVacacionalDTO dto = mock(MovVacacionalDTO.class);
        when(repository.findByFechaBetween(any(LocalDate.class), any(LocalDate.class), eq(pageable)))
                .thenReturn(new PageImpl<>(List.of(entity)));
        when(mapper.toDTO(entity)).thenReturn(dto);
        Page<MovVacacionalDTO> result = service.filtrarPorFechas(LocalDate.now().minusDays(5), LocalDate.now(), pageable);
        assertEquals(1, result.getTotalElements());
        assertEquals(dto, result.getContent().getFirst());
    }

    @Test
    void filtrarPorTipo_deberiaRetornarPagina() {
        Pageable pageable = mock(Pageable.class);
        MovVacacional entity = mock(MovVacacional.class);
        MovVacacionalDTO dto = mock(MovVacacionalDTO.class);
        when(repository.findByTipo(eq("GOCE"), eq(pageable))).thenReturn(new PageImpl<>(List.of(entity)));
        when(mapper.toDTO(entity)).thenReturn(dto);
        Page<MovVacacionalDTO> result = service.filtrarPorTipo("GOCE", pageable);
        assertEquals(1, result.getTotalElements());
        assertEquals(dto, result.getContent().getFirst());
    }

    @Test
    void filtrarPorOrigen_deberiaRetornarPagina() {
        Pageable pageable = mock(Pageable.class);
        MovVacacional entity = mock(MovVacacional.class);
        MovVacacionalDTO dto = mock(MovVacacionalDTO.class);
        when(repository.findByOrigen(eq("MANUAL"), eq(pageable))).thenReturn(new PageImpl<>(List.of(entity)));
        when(mapper.toDTO(entity)).thenReturn(dto);
        Page<MovVacacionalDTO> result = service.filtrarPorOrigen("MANUAL", pageable);
        assertEquals(1, result.getTotalElements());
        assertEquals(dto, result.getContent().getFirst());
    }

    @Test
    void listarPorEmpleado_deberiaRetornarPagina() {
        Pageable pageable = mock(Pageable.class);
        MovVacacional entity = mock(MovVacacional.class);
        MovVacacionalDTO dto = mock(MovVacacionalDTO.class);
        when(empleadoRepo.existsById(1L)).thenReturn(true);
        when(repository.findByEmpleado(1L, pageable)).thenReturn(new PageImpl<>(List.of(entity)));
        when(mapper.toDTO(entity)).thenReturn(dto);
        Page<MovVacacionalDTO> result = service.listarPorEmpleado(1L, pageable);
        assertEquals(1, result.getTotalElements());
        assertEquals(dto, result.getContent().getFirst());
    }

    @Test
    void listarPorEmpleado_deberiaLanzarExcepcionSiIdInvalido() {
        Pageable pageable = mock(Pageable.class);
        assertThrows(MovVacacionalException.class, () -> service.listarPorEmpleado(0L, pageable));
        assertThrows(MovVacacionalException.class, () -> service.listarPorEmpleado(null, pageable));
    }

    @Test
    void listarPorEmpleado_deberiaLanzarExcepcionSiEmpleadoNoExiste() {
        Pageable pageable = mock(Pageable.class);
        when(empleadoRepo.existsById(1L)).thenReturn(false);
        assertThrows(MovVacacionalException.class, () -> service.listarPorEmpleado(1L, pageable));
    }
}

