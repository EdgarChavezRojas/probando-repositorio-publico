package org.example.apprrhh.sucursal.application;

import org.example.apprrhh.sucursal.application.dto.SucursalDTO;
import org.example.apprrhh.sucursal.application.dto.SucursalRequest;
import org.example.apprrhh.sucursal.application.mapper.SucursalMapper;
import org.example.apprrhh.sucursal.domain.Sucursal;
import org.example.apprrhh.sucursal.domain.SucursalRepository;
import org.example.apprrhh.sucursal.infrastructure.SucursalBusinessException;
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
import static org.mockito.Mockito.*;

class SucursalServiceTest {
    @Mock
    private SucursalRepository repository;
    @Mock
    private SucursalMapper mapper;
    @InjectMocks
    private SucursalService service;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testCrear_ok() {
        SucursalRequest request = mock(SucursalRequest.class);
        when(request.ciudad()).thenReturn("Ciudad Valida");
        when(request.pais()).thenReturn("México");
        Sucursal sucursal = mock(Sucursal.class);
        Sucursal saved = mock(Sucursal.class);
        SucursalDTO dto = mock(SucursalDTO.class);
        when(mapper.toEntity(request)).thenReturn(sucursal);
        when(repository.save(sucursal)).thenReturn(saved);
        when(mapper.toDto(saved)).thenReturn(dto);
        SucursalDTO result = service.crear(request);
        assertEquals(dto, result);
    }

    @Test
    void testCrear_ciudadInvalida() {
        SucursalRequest request = mock(SucursalRequest.class);
        when(request.ciudad()).thenReturn("Ciudad123");
        when(request.pais()).thenReturn("México");
        assertThrows(SucursalBusinessException.class, () -> service.crear(request));
    }

    @Test
    void testCrear_paisInvalido() {
        SucursalRequest request = mock(SucursalRequest.class);
        when(request.ciudad()).thenReturn("Ciudad Valida");
        when(request.pais()).thenReturn("Perú");
        assertThrows(SucursalBusinessException.class, () -> service.crear(request));
    }

    @Test
    void testActualizar_ok() {
        SucursalRequest request = mock(SucursalRequest.class);
        when(request.ciudad()).thenReturn("Ciudad Valida");
        when(request.pais()).thenReturn("España");
        Sucursal existente = mock(Sucursal.class);
        Sucursal saved = mock(Sucursal.class);
        SucursalDTO dto = mock(SucursalDTO.class);
        when(repository.findById(1L)).thenReturn(Optional.of(existente));
        doNothing().when(mapper).updateEntityFromRequest(request, existente);
        when(repository.save(existente)).thenReturn(saved);
        when(mapper.toDto(saved)).thenReturn(dto);
        SucursalDTO result = service.actualizar(1L, request);
        assertEquals(dto, result);
    }

    @Test
    void testActualizar_noExiste() {
        SucursalRequest request = mock(SucursalRequest.class);
        when(request.ciudad()).thenReturn("Ciudad Valida");
        when(request.pais()).thenReturn("España");
        when(repository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(RuntimeException.class, () -> service.actualizar(1L, request));
    }

    @Test
    void testListar() {
        Pageable pageable = mock(Pageable.class);
        Sucursal entity = mock(Sucursal.class);
        SucursalDTO dto = mock(SucursalDTO.class);
        Page<Sucursal> page = new PageImpl<>(Collections.singletonList(entity));
        when(repository.findAll(pageable)).thenReturn(page);
        when(mapper.toDto(entity)).thenReturn(dto);
        Page<SucursalDTO> result = service.listar(pageable);
        assertEquals(1, result.getTotalElements());
        assertEquals(dto, result.getContent().getFirst());
    }

    @Test
    void testObtenerPorId_ok() {
        Sucursal entity = mock(Sucursal.class);
        SucursalDTO dto = mock(SucursalDTO.class);
        when(repository.findById(1L)).thenReturn(Optional.of(entity));
        when(mapper.toDto(entity)).thenReturn(dto);
        SucursalDTO result = service.obtenerPorId(1L);
        assertEquals(dto, result);
    }

    @Test
    void testObtenerPorId_noExiste() {
        when(repository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(RuntimeException.class, () -> service.obtenerPorId(1L));
    }

    @Test
    void testEliminar() {
        doNothing().when(repository).deleteById(1L);
        service.eliminar(1L);
        verify(repository).deleteById(1L);
    }
}

