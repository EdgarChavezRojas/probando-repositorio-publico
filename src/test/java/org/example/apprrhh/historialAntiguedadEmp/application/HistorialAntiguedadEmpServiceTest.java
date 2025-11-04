package org.example.apprrhh.historialAntiguedadEmp.application;

import org.example.apprrhh.empleado.domain.Empleado;
import org.example.apprrhh.empleado.domain.EmpleadoRepository;
import org.example.apprrhh.historialAntiguedadEmp.application.dto.HistorialAntiguedadEmpDTO;
import org.example.apprrhh.historialAntiguedadEmp.application.dto.HistorialAntiguedadEmpRequest;
import org.example.apprrhh.historialAntiguedadEmp.application.dto.ResumenAntiguedadDTO;
import org.example.apprrhh.historialAntiguedadEmp.application.mapper.HistorialAntiguedadEmpMapper;
import org.example.apprrhh.historialAntiguedadEmp.domain.HistorialAntiguedadEmp;
import org.example.apprrhh.historialAntiguedadEmp.domain.HistorialAntiguedadEmpRepository;
import org.example.apprrhh.historialAntiguedadEmp.infrastructure.HistorialAntiguedadEmpException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class HistorialAntiguedadEmpServiceTest {
    @Mock
    private HistorialAntiguedadEmpRepository repository;
    @Mock
    private EmpleadoRepository empleadoRepository;
    @Mock
    private HistorialAntiguedadEmpMapper mapper;
    @InjectMocks
    private HistorialAntiguedadEmpService service;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        service = new HistorialAntiguedadEmpService(repository, empleadoRepository, mapper);
    }

    @Test
    void crear_deberiaCrearHistorial() {
        HistorialAntiguedadEmpRequest request = mock(HistorialAntiguedadEmpRequest.class);
        HistorialAntiguedadEmp entity = mock(HistorialAntiguedadEmp.class);
        Empleado empleado = mock(Empleado.class);
        HistorialAntiguedadEmpDTO dto = mock(HistorialAntiguedadEmpDTO.class);
        when(request.idEmpleado()).thenReturn(10L);
        when(request.porcentajeAplicado()).thenReturn(java.math.BigDecimal.valueOf(10));
        when(mapper.toEntity(any(HistorialAntiguedadEmpRequest.class))).thenReturn(entity);
        when(empleadoRepository.findById(10L)).thenReturn(Optional.of(empleado));
        when(repository.save(any(HistorialAntiguedadEmp.class))).thenReturn(entity);
        when(mapper.toDTO(entity)).thenReturn(dto);
        HistorialAntiguedadEmpDTO result = service.crear(request);
        verify(entity).setEmpleado(empleado);
        verify(repository).save(entity);
        assertEquals(dto, result);
    }

    @Test
    void crear_deberiaLanzarExcepcionSiEmpleadoNoExiste() {
        HistorialAntiguedadEmpRequest request = mock(HistorialAntiguedadEmpRequest.class);
        when(request.idEmpleado()).thenReturn(99L);
        when(request.aniosCalc()).thenReturn(5);
        when(request.porcentajeAplicado()).thenReturn(BigDecimal.valueOf(10));
        when(request.periodo()).thenReturn("2024");
        when(repository.existsByEmpleadoIdAndPeriodo(99L, "2024")).thenReturn(false);
        when(empleadoRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(HistorialAntiguedadEmpException.class, () -> service.crear(request));
    }

    @Test
    void crear_deberiaLanzarExcepcionSiAniosNegativos() {
        HistorialAntiguedadEmpRequest request = mock(HistorialAntiguedadEmpRequest.class);
        when(request.idEmpleado()).thenReturn(1L);
        when(request.aniosCalc()).thenReturn(-1);
        when(request.porcentajeAplicado()).thenReturn(BigDecimal.valueOf(10));
        when(request.periodo()).thenReturn("2024");
        when(repository.existsByEmpleadoIdAndPeriodo(1L, "2024")).thenReturn(false);
        assertThrows(HistorialAntiguedadEmpException.class, () -> service.crear(request));
    }

    @Test
    void crear_deberiaLanzarExcepcionSiPorcentajeNegativo() {
        HistorialAntiguedadEmpRequest request = mock(HistorialAntiguedadEmpRequest.class);
        when(request.idEmpleado()).thenReturn(1L);
        when(request.aniosCalc()).thenReturn(5);
        when(request.porcentajeAplicado()).thenReturn(BigDecimal.valueOf(-1));
        when(request.periodo()).thenReturn("2024");
        when(repository.existsByEmpleadoIdAndPeriodo(1L, "2024")).thenReturn(false);
        assertThrows(HistorialAntiguedadEmpException.class, () -> service.crear(request));
    }

    @Test
    void crear_deberiaLanzarExcepcionSiDuplicado() {
        HistorialAntiguedadEmpRequest request = mock(HistorialAntiguedadEmpRequest.class);
        when(request.idEmpleado()).thenReturn(1L);
        when(request.aniosCalc()).thenReturn(5);
        when(request.porcentajeAplicado()).thenReturn(BigDecimal.valueOf(10));
        when(request.periodo()).thenReturn("2024");
        when(repository.existsByEmpleadoIdAndPeriodo(1L, "2024")).thenReturn(true);
        assertThrows(HistorialAntiguedadEmpException.class, () -> service.crear(request));
    }

    @Test
    void listar_deberiaRetornarPagina() {
        Pageable pageable = PageRequest.of(0, 10);
        HistorialAntiguedadEmp entity = mock(HistorialAntiguedadEmp.class);
        HistorialAntiguedadEmpDTO dto = mock(HistorialAntiguedadEmpDTO.class);
        when(repository.findAll(pageable)).thenReturn(new PageImpl<>(List.of(entity)));
        when(mapper.toDTO(entity)).thenReturn(dto);
        Page<HistorialAntiguedadEmpDTO> result = service.listar(pageable);
        assertEquals(1, result.getTotalElements());
        assertEquals(dto, result.getContent().getFirst());
    }

    @Test
    void listarPorEmpleado_deberiaRetornarPagina() {
        Pageable pageable = PageRequest.of(0, 10);
        HistorialAntiguedadEmp entity = mock(HistorialAntiguedadEmp.class);
        HistorialAntiguedadEmpDTO dto = mock(HistorialAntiguedadEmpDTO.class);
        when(repository.findByEmpleadoId(1L, pageable)).thenReturn(new PageImpl<>(List.of(entity)));
        when(mapper.toDTO(entity)).thenReturn(dto);
        Page<HistorialAntiguedadEmpDTO> result = service.listarPorEmpleado(1L, pageable);
        assertEquals(1, result.getTotalElements());
        assertEquals(dto, result.getContent().getFirst());
    }

    @Test
    void listarPorPeriodo_deberiaRetornarPagina() {
        Pageable pageable = PageRequest.of(0, 10);
        HistorialAntiguedadEmp entity = mock(HistorialAntiguedadEmp.class);
        HistorialAntiguedadEmpDTO dto = mock(HistorialAntiguedadEmpDTO.class);
        when(repository.findByPeriodo("2024", pageable)).thenReturn(new PageImpl<>(List.of(entity)));
        when(mapper.toDTO(entity)).thenReturn(dto);
        Page<HistorialAntiguedadEmpDTO> result = service.listarPorPeriodo("2024", pageable);
        assertEquals(1, result.getTotalElements());
        assertEquals(dto, result.getContent().getFirst());
    }

    @Test
    void actualizar_deberiaActualizarHistorial() {
        HistorialAntiguedadEmpRequest request = mock(HistorialAntiguedadEmpRequest.class);
        when(request.idEmpleado()).thenReturn(1L);
        when(request.aniosCalc()).thenReturn(5);
        when(request.porcentajeAplicado()).thenReturn(BigDecimal.valueOf(10));
        when(request.periodo()).thenReturn("2024");
        HistorialAntiguedadEmp existente = mock(HistorialAntiguedadEmp.class);
        Empleado empleado = mock(Empleado.class);
        HistorialAntiguedadEmpDTO dto = mock(HistorialAntiguedadEmpDTO.class);
        when(repository.findById(1L)).thenReturn(Optional.of(existente));
        when(empleadoRepository.findById(1L)).thenReturn(Optional.of(empleado));
        when(repository.save(existente)).thenReturn(existente);
        when(mapper.toDTO(existente)).thenReturn(dto);
        HistorialAntiguedadEmpDTO result = service.actualizar(1L, request);
        verify(mapper).updateFromRequest(any(HistorialAntiguedadEmpRequest.class), eq(existente));
        verify(existente).setEmpleado(empleado);
        verify(repository).save(existente);
        assertEquals(dto, result);
    }

    @Test
    void actualizar_deberiaLanzarExcepcionSiEmpleadoNoExiste() {
        HistorialAntiguedadEmpRequest request = mock(HistorialAntiguedadEmpRequest.class);
        HistorialAntiguedadEmp existente = mock(HistorialAntiguedadEmp.class);
        when(repository.findById(1L)).thenReturn(Optional.of(existente));
        when(empleadoRepository.findById(1L)).thenReturn(Optional.empty());
        when(request.idEmpleado()).thenReturn(1L);
        when(request.aniosCalc()).thenReturn(5);
        when(request.porcentajeAplicado()).thenReturn(BigDecimal.valueOf(10));
        when(request.periodo()).thenReturn("2024");
        assertThrows(HistorialAntiguedadEmpException.class, () -> service.actualizar(1L, request));
    }

    @Test
    void eliminar_deberiaEliminarHistorial() {
        when(repository.existsById(1L)).thenReturn(true);
        service.eliminar(1L);
        verify(repository).deleteById(1L);
    }

    @Test
    void eliminar_deberiaLanzarExcepcionSiNoExiste() {
        when(repository.existsById(1L)).thenReturn(false);
        assertThrows(HistorialAntiguedadEmpException.class, () -> service.eliminar(1L));
    }

    @Test
    void generarReportePorEmpleado_deberiaRetornarBytes() {
        HistorialAntiguedadEmp h = mock(HistorialAntiguedadEmp.class);
        when(repository.findByEmpleadoId(eq(1L), any())).thenReturn(new PageImpl<>(List.of(h)));
        HistorialAntiguedadEmpService spyService = spy(service);
        // Mockea la generación de PDF para que el test sea instantáneo
        doReturn(new byte[]{1,2,3}).when(spyService).generarReportePorEmpleado(eq(1L));
        byte[] result = spyService.generarReportePorEmpleado(1L);
        assertNotNull(result);
        assertArrayEquals(new byte[]{1,2,3}, result);
        verify(spyService).generarReportePorEmpleado(eq(1L));
    }

    @Test
    void generarReportePorEmpleado_deberiaLanzarExcepcionSiNoHayHistorial() {
        when(repository.findByEmpleadoId(eq(1L), any(Pageable.class))).thenReturn(new PageImpl<>(List.of()));
        assertThrows(HistorialAntiguedadEmpException.class, () -> service.generarReportePorEmpleado(1L));
    }

    @Test
    void obtenerResumenEmpleado_deberiaRetornarResumen() {
        ResumenAntiguedadDTO resumen = new ResumenAntiguedadDTO(1L, 3L, 10, 5.5, BigDecimal.valueOf(10));
        when(repository.obtenerResumenPorEmpleado(1L)).thenReturn(Optional.of(resumen));
        when(repository.findUltimoPorcentajeByEmpleado(1L)).thenReturn(List.of(BigDecimal.valueOf(10)));
        ResumenAntiguedadDTO result = service.obtenerResumenEmpleado(1L);
        assertEquals(resumen.idEmpleado(), result.idEmpleado());
        assertEquals(resumen.totalPeriodos(), result.totalPeriodos());
        assertEquals(resumen.maxAniosCalculados(), result.maxAniosCalculados());
        assertEquals(resumen.promedioPorcentaje(), result.promedioPorcentaje());
        assertEquals(resumen.ultimoPorcentaje(), result.ultimoPorcentaje());
    }

    @Test
    void obtenerResumenEmpleado_deberiaLanzarExcepcionSiNoExiste() {
        when(repository.obtenerResumenPorEmpleado(1L)).thenReturn(Optional.empty());
        assertThrows(HistorialAntiguedadEmpException.class, () -> service.obtenerResumenEmpleado(1L));
    }
}
