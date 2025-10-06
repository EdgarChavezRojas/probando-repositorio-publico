package org.example.apprrhh.departamento.application;

import org.example.apprrhh.departamento.application.dto.DepartamentoDTO;
import org.example.apprrhh.departamento.application.dto.DepartamentoRequest;
import org.example.apprrhh.departamento.application.mapper.DepartamentoMapper;
import org.example.apprrhh.departamento.domain.Departamento;
import org.example.apprrhh.departamento.domain.DepartamentoRepository;
import org.example.apprrhh.departamento.infrastructure.DepartamentoException;
import org.example.apprrhh.empleado.domain.Empleado;
import org.example.apprrhh.empleado.domain.EmpleadoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class DepartamentoServiceTest {
    @Mock
    private DepartamentoRepository repository;
    @Mock
    private DepartamentoMapper mapper;
    @Mock
    private EmpleadoRepository empleadoRepository;
    @InjectMocks
    private DepartamentoService service;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void create_deberiaCrearDepartamento() {
        DepartamentoRequest request = mock(DepartamentoRequest.class);
        Departamento depto = mock(Departamento.class);
        DepartamentoDTO dto = mock(DepartamentoDTO.class);
        DepartamentoService spyService = spy(service);
        doReturn(request).when(spyService).sanitizarRequest(any(DepartamentoRequest.class));
        when(request.nombre()).thenReturn("TI");
        when(request.idJefe()).thenReturn(null); // Sin jefe
        when(repository.existsByNombre("TI")).thenReturn(false);
        when(mapper.toEntity(request)).thenReturn(depto); // Asegura que no sea null
        when(repository.save(depto)).thenReturn(depto);
        when(mapper.toDto(depto)).thenReturn(dto);
        DepartamentoDTO result = spyService.create(request);
        assertEquals(dto, result);
    }

    @Test
    void create_deberiaCrearDepartamentoConJefe() {
        DepartamentoRequest request = mock(DepartamentoRequest.class);
        Departamento depto = mock(Departamento.class);
        DepartamentoDTO dto = mock(DepartamentoDTO.class);
        Empleado jefe = mock(Empleado.class);
        DepartamentoService spyService = spy(service);
        doReturn(request).when(spyService).sanitizarRequest(any(DepartamentoRequest.class));
        when(request.nombre()).thenReturn("TI");
        when(request.idJefe()).thenReturn(5L); // Jefe con id 5
        when(repository.existsByNombre("TI")).thenReturn(false);
        when(mapper.toEntity(request)).thenReturn(depto);
        when(empleadoRepository.findById(5L)).thenReturn(Optional.of(jefe));
        when(repository.save(depto)).thenReturn(depto);
        when(mapper.toDto(depto)).thenReturn(dto);
        DepartamentoDTO result = spyService.create(request);
        assertEquals(dto, result);
        verify(depto).setJefe(jefe);
    }

    @Test
    void create_deberiaLanzarExcepcionSiNombreDuplicado() {
        DepartamentoRequest request = mock(DepartamentoRequest.class);
        when(request.nombre()).thenReturn("TI");
        when(repository.existsByNombre("TI")).thenReturn(true);
        DepartamentoException ex = assertThrows(DepartamentoException.class, () -> service.create(request));
        assertTrue(ex.getMessage().contains("Ya existe un departamento con ese nombre"));
    }

    @Test
    void findById_deberiaRetornarDTO() {
        Departamento depto = mock(Departamento.class);
        DepartamentoDTO dto = mock(DepartamentoDTO.class);
        when(repository.findById(1L)).thenReturn(Optional.of(depto));
        when(mapper.toDto(depto)).thenReturn(dto);
        DepartamentoDTO result = service.findById(1L);
        assertEquals(dto, result);
    }

    @Test
    void findById_deberiaLanzarExcepcionSiNoExiste() {
        when(repository.findById(1L)).thenReturn(Optional.empty());
        DepartamentoException ex = assertThrows(DepartamentoException.class, () -> service.findById(1L));
        assertTrue(ex.getMessage().contains("Departamento no encontrado"));
    }

    @Test
    void findAll_deberiaRetornarPage() {
        Pageable pageable = mock(Pageable.class);
        Departamento depto = mock(Departamento.class);
        DepartamentoDTO dto = mock(DepartamentoDTO.class);
        Page<Departamento> page = new PageImpl<>(List.of(depto));
        when(repository.findAll(pageable)).thenReturn(page);
        when(mapper.toDto(depto)).thenReturn(dto);
        Page<DepartamentoDTO> result = service.findAll(pageable);
        assertEquals(1, result.getTotalElements());
        assertEquals(dto, result.getContent().getFirst());
    }

    @Test
    void update_deberiaActualizarDepartamento() {
        DepartamentoRequest request = mock(DepartamentoRequest.class);
        Departamento depto = mock(Departamento.class);
        Empleado jefe = mock(Empleado.class);
        DepartamentoDTO dto = mock(DepartamentoDTO.class);
        when(repository.findById(1L)).thenReturn(Optional.of(depto));
        when(depto.getNombre()).thenReturn("TI");
        when(request.nombre()).thenReturn("TI");
        when(request.descripcion()).thenReturn("desc");
        when(request.idJefe()).thenReturn(2L);
        when(empleadoRepository.findById(2L)).thenReturn(Optional.of(jefe));
        when(repository.save(depto)).thenReturn(depto);
        when(mapper.toDto(depto)).thenReturn(dto);
        DepartamentoDTO result = service.update(1L, request);
        assertEquals(dto, result);
        verify(depto).setNombre("TI");
        verify(depto).setDescripcion("desc");
        verify(depto).setJefe(jefe);
    }

    @Test
    void update_deberiaLanzarExcepcionSiNoExiste() {
        DepartamentoRequest request = mock(DepartamentoRequest.class);
        when(repository.findById(1L)).thenReturn(Optional.empty());
        DepartamentoException ex = assertThrows(DepartamentoException.class, () -> service.update(1L, request));
        assertTrue(ex.getMessage().contains("Departamento no encontrado"));
    }

    @Test
    void update_deberiaLanzarExcepcionSiNombreDuplicado() {
        DepartamentoRequest request = mock(DepartamentoRequest.class);
        Departamento depto = mock(Departamento.class);
        when(repository.findById(1L)).thenReturn(Optional.of(depto));
        when(depto.getNombre()).thenReturn("TI");
        when(request.nombre()).thenReturn("RRHH");
        when(repository.existsByNombre("RRHH")).thenReturn(true);
        DepartamentoException ex = assertThrows(DepartamentoException.class, () -> service.update(1L, request));
        assertTrue(ex.getMessage().contains("Ya existe un departamento con ese nombre"));
    }

    @Test
    void update_deberiaLanzarExcepcionSiJefeNoExiste() {
        DepartamentoRequest request = mock(DepartamentoRequest.class);
        Departamento depto = mock(Departamento.class);
        when(repository.findById(1L)).thenReturn(Optional.of(depto));
        when(depto.getNombre()).thenReturn("TI");
        when(request.nombre()).thenReturn("TI");
        when(request.descripcion()).thenReturn("desc");
        when(request.idJefe()).thenReturn(2L);
        when(empleadoRepository.findById(2L)).thenReturn(Optional.empty());
        DepartamentoException ex = assertThrows(DepartamentoException.class, () -> service.update(1L, request));
        assertTrue(ex.getMessage().contains("Jefe no encontrado"));
    }

    @Test
    void findByName_deberiaRetornarLista() {
        Departamento depto = mock(Departamento.class);
        DepartamentoDTO dto = mock(DepartamentoDTO.class);
        when(repository.findByNombre("TI")).thenReturn(List.of(depto));
        when(mapper.toDto(depto)).thenReturn(dto);
        List<DepartamentoDTO> result = service.findByName("TI");
        assertEquals(1, result.size());
        assertEquals(dto, result.getFirst());
    }

    @Test
    void delete_deberiaEliminarDepartamento() {
        Departamento depto = mock(Departamento.class);
        when(repository.findById(1L)).thenReturn(Optional.of(depto));
        doNothing().when(repository).deleteById(1L);
        service.delete(1L);
        verify(repository).deleteById(1L);
    }

    @Test
    void delete_deberiaLanzarExcepcionSiNoExiste() {
        when(repository.findById(1L)).thenReturn(Optional.empty());
        DepartamentoException ex = assertThrows(DepartamentoException.class, () -> service.delete(1L));
        assertTrue(ex.getMessage().contains("Departamento no encontrado"));
    }
}
