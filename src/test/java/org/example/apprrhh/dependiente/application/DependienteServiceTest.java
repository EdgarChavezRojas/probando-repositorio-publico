package org.example.apprrhh.dependiente.application;

import org.example.apprrhh.dependiente.application.dto.DependienteDTO;
import org.example.apprrhh.dependiente.application.dto.DependienteRequest;
import org.example.apprrhh.dependiente.application.mapper.DependienteMapper;
import org.example.apprrhh.dependiente.domain.Dependiente;
import org.example.apprrhh.dependiente.domain.DependienteRepository;
import org.example.apprrhh.dependiente.infrastructure.DependienteException;
import org.example.apprrhh.empleado.domain.Empleado;
import org.example.apprrhh.empleado.domain.EmpleadoRepository;
import org.example.apprrhh.tipoDependiente.domain.TipoDependiente;
import org.example.apprrhh.tipoDependiente.domain.TipoDependienteRepository;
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
import static org.mockito.Mockito.*;

class DependienteServiceTest {
    @Mock
    private DependienteRepository repository;
    @Mock
    private DependienteMapper mapper;
    @Mock
    private EmpleadoRepository empleadoRepository;
    @Mock
    private TipoDependienteRepository tipoRepository;
    @InjectMocks
    private DependienteService service;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void crear_deberiaCrearDependiente() {
        DependienteRequest request = mock(DependienteRequest.class);
        Dependiente entity = mock(Dependiente.class);
        Empleado empleado = mock(Empleado.class);
        TipoDependiente tipo = mock(TipoDependiente.class);
        DependienteDTO dto = mock(DependienteDTO.class);
        when(request.fechaNacimiento()).thenReturn(LocalDate.of(2000, 1, 1));
        when(request.nroDoc()).thenReturn("12345");
        when(request.idEmpleado()).thenReturn(1L);
        when(request.idTipoDep()).thenReturn(2L);
        when(mapper.toEntity(request)).thenReturn(entity);
        when(empleadoRepository.findById(1L)).thenReturn(Optional.of(empleado));
        when(tipoRepository.findById(2L)).thenReturn(Optional.of(tipo));
        when(repository.save(entity)).thenReturn(entity);
        when(mapper.toDTO(entity)).thenReturn(dto);
        DependienteDTO result = service.crear(request);
        assertEquals(dto, result);
        verify(entity).setEmpleado(empleado);
        verify(entity).setTipoDependiente(tipo);
    }

    @Test
    void crear_deberiaLanzarExcepcionSiFechaFutura() {
        DependienteRequest request = mock(DependienteRequest.class);
        when(request.fechaNacimiento()).thenReturn(LocalDate.now().plusDays(1));
        when(request.nroDoc()).thenReturn("12345");
        DependienteException ex = assertThrows(DependienteException.class, () -> service.crear(request));
        assertTrue(ex.getMessage().contains("fecha de nacimiento no puede ser futura"));
    }

    @Test
    void crear_deberiaLanzarExcepcionSiNroDocCorto() {
        DependienteRequest request = mock(DependienteRequest.class);
        when(request.fechaNacimiento()).thenReturn(LocalDate.of(2000, 1, 1));
        when(request.nroDoc()).thenReturn("123");
        DependienteException ex = assertThrows(DependienteException.class, () -> service.crear(request));
        assertTrue(ex.getMessage().contains("número de documento es demasiado corto"));
    }

    @Test
    void crear_deberiaLanzarExcepcionSiEmpleadoNoExiste() {
        DependienteRequest request = mock(DependienteRequest.class);
        Dependiente entity = mock(Dependiente.class);
        when(request.fechaNacimiento()).thenReturn(LocalDate.of(2000, 1, 1));
        when(request.nroDoc()).thenReturn("12345");
        when(request.idEmpleado()).thenReturn(1L);
        when(request.idTipoDep()).thenReturn(2L);
        when(mapper.toEntity(request)).thenReturn(entity);
        when(empleadoRepository.findById(1L)).thenReturn(Optional.empty());
        DependienteException ex = assertThrows(DependienteException.class, () -> service.crear(request));
        assertTrue(ex.getMessage().contains("Empleado no encontrado"));
    }

    @Test
    void crear_deberiaLanzarExcepcionSiTipoNoExiste() {
        DependienteRequest request = mock(DependienteRequest.class);
        Dependiente entity = mock(Dependiente.class);
        Empleado empleado = mock(Empleado.class);
        when(request.fechaNacimiento()).thenReturn(LocalDate.of(2000, 1, 1));
        when(request.nroDoc()).thenReturn("12345");
        when(request.idEmpleado()).thenReturn(1L);
        when(request.idTipoDep()).thenReturn(2L);
        when(mapper.toEntity(request)).thenReturn(entity);
        when(empleadoRepository.findById(1L)).thenReturn(Optional.of(empleado));
        when(tipoRepository.findById(2L)).thenReturn(Optional.empty());
        DependienteException ex = assertThrows(DependienteException.class, () -> service.crear(request));
        assertTrue(ex.getMessage().contains("Tipo de dependiente no encontrado"));
    }

    @Test
    void obtener_deberiaRetornarDTO() {
        Dependiente entity = mock(Dependiente.class);
        DependienteDTO dto = mock(DependienteDTO.class);
        when(repository.findById(1L)).thenReturn(Optional.of(entity));
        when(mapper.toDTO(entity)).thenReturn(dto);
        DependienteDTO result = service.obtener(1L);
        assertEquals(dto, result);
    }

    @Test
    void obtener_deberiaLanzarExcepcionSiNoExiste() {
        when(repository.findById(1L)).thenReturn(Optional.empty());
        DependienteException ex = assertThrows(DependienteException.class, () -> service.obtener(1L));
        assertTrue(ex.getMessage().contains("Dependiente no encontrado"));
    }

    @Test
    void listar_deberiaRetornarPage() {
        Pageable pageable = mock(Pageable.class);
        Dependiente entity = mock(Dependiente.class);
        DependienteDTO dto = mock(DependienteDTO.class);
        Page<Dependiente> page = new PageImpl<>(List.of(entity));
        when(repository.findAll(pageable)).thenReturn(page);
        when(mapper.toDTO(entity)).thenReturn(dto);
        Page<DependienteDTO> result = service.listar(pageable);
        assertEquals(1, result.getTotalElements());
        assertEquals(dto, result.getContent().getFirst());
    }

    @Test
    void actualizar_deberiaActualizarDependiente() {
        DependienteRequest request = mock(DependienteRequest.class);
        Dependiente existente = mock(Dependiente.class);
        Empleado empleado = mock(Empleado.class);
        TipoDependiente tipo = mock(TipoDependiente.class);
        DependienteDTO dto = mock(DependienteDTO.class);
        when(request.fechaNacimiento()).thenReturn(LocalDate.of(2000, 1, 1));
        when(request.nroDoc()).thenReturn("12345");
        when(request.idEmpleado()).thenReturn(1L);
        when(request.idTipoDep()).thenReturn(2L);
        when(repository.findById(1L)).thenReturn(Optional.of(existente));
        doNothing().when(mapper).updateFromRequest(request, existente);
        when(empleadoRepository.findById(1L)).thenReturn(Optional.of(empleado));
        when(tipoRepository.findById(2L)).thenReturn(Optional.of(tipo));
        when(repository.save(existente)).thenReturn(existente);
        when(mapper.toDTO(existente)).thenReturn(dto);
        DependienteDTO result = service.actualizar(1L, request);
        assertEquals(dto, result);
        verify(existente).setEmpleado(empleado);
        verify(existente).setTipoDependiente(tipo);
    }

    @Test
    void actualizar_deberiaLanzarExcepcionSiNoExiste() {
        DependienteRequest request = mock(DependienteRequest.class);
        when(request.fechaNacimiento()).thenReturn(LocalDate.of(2000, 1, 1));
        when(request.nroDoc()).thenReturn("12345");
        when(repository.findById(1L)).thenReturn(Optional.empty());
        DependienteException ex = assertThrows(DependienteException.class, () -> service.actualizar(1L, request));
        assertTrue(ex.getMessage().contains("Dependiente no encontrado"));
    }

    @Test
    void actualizar_deberiaLanzarExcepcionSiEmpleadoNoExiste() {
        DependienteRequest request = mock(DependienteRequest.class);
        Dependiente existente = mock(Dependiente.class);
        when(request.fechaNacimiento()).thenReturn(LocalDate.of(2000, 1, 1));
        when(request.nroDoc()).thenReturn("12345");
        when(request.idEmpleado()).thenReturn(1L);
        when(request.idTipoDep()).thenReturn(2L);
        when(repository.findById(1L)).thenReturn(Optional.of(existente));
        doNothing().when(mapper).updateFromRequest(request, existente);
        when(empleadoRepository.findById(1L)).thenReturn(Optional.empty());
        DependienteException ex = assertThrows(DependienteException.class, () -> service.actualizar(1L, request));
        assertTrue(ex.getMessage().contains("Empleado no encontrado"));
    }

    @Test
    void actualizar_deberiaLanzarExcepcionSiTipoNoExiste() {
        DependienteRequest request = mock(DependienteRequest.class);
        Dependiente existente = mock(Dependiente.class);
        Empleado empleado = mock(Empleado.class);
        when(request.fechaNacimiento()).thenReturn(LocalDate.of(2000, 1, 1));
        when(request.nroDoc()).thenReturn("12345");
        when(request.idEmpleado()).thenReturn(1L);
        when(request.idTipoDep()).thenReturn(2L);
        when(repository.findById(1L)).thenReturn(Optional.of(existente));
        doNothing().when(mapper).updateFromRequest(request, existente);
        when(empleadoRepository.findById(1L)).thenReturn(Optional.of(empleado));
        when(tipoRepository.findById(2L)).thenReturn(Optional.empty());
        DependienteException ex = assertThrows(DependienteException.class, () -> service.actualizar(1L, request));
        assertTrue(ex.getMessage().contains("Tipo de dependiente no encontrado"));
    }

    @Test
    void eliminar_deberiaEliminar() {
        Dependiente entity = mock(Dependiente.class);
        when(repository.findById(1L)).thenReturn(Optional.of(entity));
        doNothing().when(repository).deleteById(1L);
        service.eliminar(1L);
        verify(repository).deleteById(1L);
    }

    @Test
    void eliminar_deberiaLanzarExcepcionSiNoExiste() {
        when(repository.findById(1L)).thenReturn(Optional.empty());
        DependienteException ex = assertThrows(DependienteException.class, () -> service.eliminar(1L));
        assertTrue(ex.getMessage().contains("Dependiente no encontrado"));
    }

    @Test
    void listarPorEmpleado_deberiaRetornarPage() {
        Pageable pageable = mock(Pageable.class);
        Dependiente entity = mock(Dependiente.class);
        DependienteDTO dto = mock(DependienteDTO.class);
        Page<Dependiente> page = new PageImpl<>(List.of(entity));
        when(repository.findByEmpleado(1L, pageable)).thenReturn(page);
        when(mapper.toDTO(entity)).thenReturn(dto);
        Page<DependienteDTO> result = service.listarPorEmpleado(1L, pageable);
        assertEquals(1, result.getTotalElements());
        assertEquals(dto, result.getContent().getFirst());
    }

    @Test
    void listarBeneficiarios_deberiaRetornarPage() {
        Pageable pageable = mock(Pageable.class);
        Dependiente entity = mock(Dependiente.class);
        DependienteDTO dto = mock(DependienteDTO.class);
        Page<Dependiente> page = new PageImpl<>(List.of(entity));
        when(repository.findBeneficiarios(pageable)).thenReturn(page);
        when(mapper.toDTO(entity)).thenReturn(dto);
        Page<DependienteDTO> result = service.listarBeneficiarios(pageable);
        assertEquals(1, result.getTotalElements());
        assertEquals(dto, result.getContent().getFirst());
    }
}

