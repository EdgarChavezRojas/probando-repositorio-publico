package org.example.apprrhh.saldoVacaciones.application;

import org.example.apprrhh.empleado.adapters.out.EmpleadoJpaRepository;
import org.example.apprrhh.empleado.domain.Empleado;
import org.example.apprrhh.politicaVacaciones.adapters.out.PoliticaVacacionesJpaRepository;
import org.example.apprrhh.politicaVacaciones.domain.PoliticaVacaciones;
import org.example.apprrhh.saldoVacaciones.application.dto.SaldoVacacionesDTO;
import org.example.apprrhh.saldoVacaciones.application.dto.SaldoVacacionesRequest;
import org.example.apprrhh.saldoVacaciones.application.mapper.SaldoVacacionesMapper;
import org.example.apprrhh.saldoVacaciones.domain.SaldoVacaciones;
import org.example.apprrhh.saldoVacaciones.domain.SaldoVacacionesRepository;
import org.example.apprrhh.saldoVacaciones.infrastructure.SaldoVacacionesException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class SaldoVacacionesServiceTest {
    @Mock
    private SaldoVacacionesRepository repository;
    @Mock
    private EmpleadoJpaRepository empleadoRepo;
    @Mock
    private PoliticaVacacionesJpaRepository politicaRepo;
    @Mock
    private SaldoVacacionesMapper mapper;
    @InjectMocks
    private SaldoVacacionesService service;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testCrear_ok() {
        SaldoVacacionesRequest request = mock(SaldoVacacionesRequest.class);
        when(request.idEmpleado()).thenReturn(1L);
        when(request.idPolitica()).thenReturn(2L);
        when(request.anio()).thenReturn(2024);
        when(request.diasTomados()).thenReturn(2);
        when(request.diasAsignados()).thenReturn(5);
        Empleado empleado = mock(Empleado.class);
        PoliticaVacaciones politica = mock(PoliticaVacaciones.class);
        SaldoVacaciones entity = mock(SaldoVacaciones.class);
        SaldoVacaciones saved = mock(SaldoVacaciones.class);
        SaldoVacacionesDTO dto = mock(SaldoVacacionesDTO.class);
        when(empleadoRepo.findById(1L)).thenReturn(Optional.of(empleado));
        when(politicaRepo.findById(2L)).thenReturn(Optional.of(politica));
        when(mapper.toEntity(request)).thenReturn(entity);
        when(repository.save(entity)).thenReturn(saved);
        when(mapper.toDTO(saved)).thenReturn(dto);
        SaldoVacacionesDTO result = service.crear(request);
        assertEquals(dto, result);
        verify(entity).setEmpleado(empleado);
        verify(entity).setPolitica(politica);
    }

    @Test
    void testCrear_empleadoNoExiste() {
        SaldoVacacionesRequest request = mock(SaldoVacacionesRequest.class);
        when(request.idEmpleado()).thenReturn(1L);
        when(request.idPolitica()).thenReturn(2L);
        when(request.anio()).thenReturn(2024);
        when(request.diasTomados()).thenReturn(2);
        when(request.diasAsignados()).thenReturn(5);
        when(empleadoRepo.findById(1L)).thenReturn(Optional.empty());
        when(politicaRepo.findById(2L)).thenReturn(Optional.of(mock(PoliticaVacaciones.class)));
        assertThrows(SaldoVacacionesException.class, () -> service.crear(request));
    }

    @Test
    void testCrear_politicaNoExiste() {
        SaldoVacacionesRequest request = mock(SaldoVacacionesRequest.class);
        when(request.idEmpleado()).thenReturn(1L);
        when(request.idPolitica()).thenReturn(2L);
        when(request.anio()).thenReturn(2024);
        when(request.diasTomados()).thenReturn(2);
        when(request.diasAsignados()).thenReturn(5);
        when(empleadoRepo.findById(1L)).thenReturn(Optional.of(mock(Empleado.class)));
        when(politicaRepo.findById(2L)).thenReturn(Optional.empty());
        assertThrows(SaldoVacacionesException.class, () -> service.crear(request));
    }

    @Test
    void testCrear_diasTomadosMayorAsignados() {
        SaldoVacacionesRequest request = mock(SaldoVacacionesRequest.class);
        when(request.idEmpleado()).thenReturn(1L);
        when(request.idPolitica()).thenReturn(2L);
        when(request.anio()).thenReturn(2024);
        when(request.diasTomados()).thenReturn(10);
        when(request.diasAsignados()).thenReturn(5);
        assertThrows(SaldoVacacionesException.class, () -> service.crear(request));
    }

    @Test
    void testActualizar_ok() {
        SaldoVacacionesRequest request = mock(SaldoVacacionesRequest.class);
        when(request.idEmpleado()).thenReturn(1L);
        when(request.idPolitica()).thenReturn(2L);
        when(request.anio()).thenReturn(2024);
        when(request.diasTomados()).thenReturn(2);
        when(request.diasAsignados()).thenReturn(5);
        Empleado empleado = mock(Empleado.class);
        PoliticaVacaciones politica = mock(PoliticaVacaciones.class);
        SaldoVacaciones existente = mock(SaldoVacaciones.class);
        SaldoVacaciones saved = mock(SaldoVacaciones.class);
        SaldoVacacionesDTO dto = mock(SaldoVacacionesDTO.class);
        when(repository.findById(1L)).thenReturn(Optional.of(existente));
        when(empleadoRepo.findById(1L)).thenReturn(Optional.of(empleado));
        when(politicaRepo.findById(2L)).thenReturn(Optional.of(politica));
        doNothing().when(mapper).updateFromRequest(request, existente);
        when(repository.save(existente)).thenReturn(saved);
        when(mapper.toDTO(saved)).thenReturn(dto);
        SaldoVacacionesDTO result = service.actualizar(1L, request);
        assertEquals(dto, result);
        verify(existente).setEmpleado(empleado);
        verify(existente).setPolitica(politica);
    }

    @Test
    void testActualizar_noExiste() {
        SaldoVacacionesRequest request = mock(SaldoVacacionesRequest.class);
        when(repository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(SaldoVacacionesException.class, () -> service.actualizar(1L, request));
    }

    @Test
    void testEliminar_ok() {
        SaldoVacaciones existente = mock(SaldoVacaciones.class);
        when(repository.findById(1L)).thenReturn(Optional.of(existente));
        doNothing().when(repository).deleteById(1L);
        service.eliminar(1L);
        verify(repository).deleteById(1L);
    }

    @Test
    void testEliminar_noExiste() {
        when(repository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(SaldoVacacionesException.class, () -> service.eliminar(1L));
    }

    @Test
    void testObtenerPorId_ok() {
        SaldoVacaciones entity = mock(SaldoVacaciones.class);
        SaldoVacacionesDTO dto = mock(SaldoVacacionesDTO.class);
        when(repository.findById(1L)).thenReturn(Optional.of(entity));
        when(mapper.toDTO(entity)).thenReturn(dto);
        SaldoVacacionesDTO result = service.obtenerPorId(1L);
        assertEquals(dto, result);
    }

    @Test
    void testObtenerPorId_noExiste() {
        when(repository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(SaldoVacacionesException.class, () -> service.obtenerPorId(1L));
    }

    @Test
    void testListar() {
        Pageable pageable = mock(Pageable.class);
        SaldoVacaciones entity = mock(SaldoVacaciones.class);
        SaldoVacacionesDTO dto = mock(SaldoVacacionesDTO.class);
        Page<SaldoVacaciones> page = new PageImpl<>(Collections.singletonList(entity));
        when(repository.findAll(pageable)).thenReturn(page);
        when(mapper.toDTO(entity)).thenReturn(dto);
        Page<SaldoVacacionesDTO> result = service.listar(pageable);
        assertEquals(1, result.getTotalElements());
        assertEquals(dto, result.getContent().getFirst());
    }

    @Test
    void testListarPorEmpleado() {
        Pageable pageable = mock(Pageable.class);
        SaldoVacaciones entity = mock(SaldoVacaciones.class);
        SaldoVacacionesDTO dto = mock(SaldoVacacionesDTO.class);
        Page<SaldoVacaciones> page = new PageImpl<>(Collections.singletonList(entity));
        when(repository.findByEmpleado(1L, pageable)).thenReturn(page);
        when(mapper.toDTO(entity)).thenReturn(dto);
        Page<SaldoVacacionesDTO> result = service.listarPorEmpleado(1L, pageable);
        assertEquals(1, result.getTotalElements());
        assertEquals(dto, result.getContent().getFirst());
    }

    @Test
    void testBuscarPorEmpleadoYAnio_ok() {
        SaldoVacaciones entity = mock(SaldoVacaciones.class);
        SaldoVacacionesDTO dto = mock(SaldoVacacionesDTO.class);
        when(repository.findByEmpleadoAndAnio(1L, 2024)).thenReturn(Optional.of(entity));
        when(mapper.toDTO(entity)).thenReturn(dto);
        SaldoVacacionesDTO result = service.buscarPorEmpleadoYAnio(1L, 2024);
        assertEquals(dto, result);
    }

    @Test
    void testBuscarPorEmpleadoYAnio_noExiste() {
        when(repository.findByEmpleadoAndAnio(1L, 2024)).thenReturn(Optional.empty());
        assertThrows(SaldoVacacionesException.class, () -> service.buscarPorEmpleadoYAnio(1L, 2024));
    }
}
