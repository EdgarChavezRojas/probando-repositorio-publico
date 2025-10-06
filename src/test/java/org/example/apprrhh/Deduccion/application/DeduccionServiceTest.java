package org.example.apprrhh.Deduccion.application;

import org.example.apprrhh.Deduccion.application.dto.DeduccionDTO;
import org.example.apprrhh.Deduccion.application.dto.DeduccionRequest;
import org.example.apprrhh.Deduccion.application.mapper.DeduccionMapper;
import org.example.apprrhh.Deduccion.domain.Deduccion;
import org.example.apprrhh.Deduccion.domain.DeduccionRepository;
import org.example.apprrhh.Deduccion.infrastructure.DeduccionBusinessException;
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
import static org.mockito.Mockito.*;

class DeduccionServiceTest {
    @Mock
    private DeduccionRepository deduccionRepository;
    @Mock
    private DeduccionMapper deduccionMapper;
    @InjectMocks
    private DeduccionService deduccionService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void findAll_deberiaRetornarPageDeDTOs() {
        Pageable pageable = mock(Pageable.class);
        Deduccion deduccion = mock(Deduccion.class);
        DeduccionDTO dto = mock(DeduccionDTO.class);
        Page<Deduccion> page = new PageImpl<>(List.of(deduccion));
        when(deduccionRepository.findAll(pageable)).thenReturn(page);
        when(deduccionMapper.toDto(deduccion)).thenReturn(dto);
        Page<DeduccionDTO> result = deduccionService.findAll(pageable);
        assertEquals(1, result.getTotalElements());
        assertEquals(dto, result.getContent().getFirst());
    }

    @Test
    void findById_deberiaRetornarDTO() {
        Deduccion deduccion = mock(Deduccion.class);
        DeduccionDTO dto = mock(DeduccionDTO.class);
        when(deduccionRepository.findById(1L)).thenReturn(Optional.of(deduccion));
        when(deduccionMapper.toDto(deduccion)).thenReturn(dto);
        Optional<DeduccionDTO> result = deduccionService.findById(1L);
        assertTrue(result.isPresent());
        assertEquals(dto, result.get());
    }

    @Test
    void findById_deberiaRetornarVacioSiNoExiste() {
        when(deduccionRepository.findById(1L)).thenReturn(Optional.empty());
        Optional<DeduccionDTO> result = deduccionService.findById(1L);
        assertTrue(result.isEmpty());
    }

    @Test
    void create_deberiaCrearDeduccion() {
        DeduccionRequest request = mock(DeduccionRequest.class);
        Deduccion deduccion = mock(Deduccion.class);
        DeduccionDTO dto = mock(DeduccionDTO.class);
        when(request.porcentaje()).thenReturn(10.0);
        when(request.montoFijo()).thenReturn(null);
        when(request.nombre()).thenReturn("Salud");
        DeduccionService spyService = spy(deduccionService);
        doReturn(request).when(spyService).sanitizarRequest(any(DeduccionRequest.class));
        when(deduccionMapper.toEntity(any(DeduccionRequest.class))).thenReturn(deduccion);
        when(deduccionRepository.save(any(Deduccion.class))).thenReturn(deduccion);
        when(deduccionMapper.toDto(any(Deduccion.class))).thenReturn(dto);
        DeduccionDTO result = spyService.create(request);
        assertEquals(dto, result);
    }

    @Test
    void create_deberiaLanzarExcepcionSiSinPorcentajeNiMonto() {
        DeduccionRequest request = mock(DeduccionRequest.class);
        when(request.porcentaje()).thenReturn(null);
        when(request.montoFijo()).thenReturn(null);
        when(request.nombre()).thenReturn("Salud");
        DeduccionBusinessException ex = assertThrows(DeduccionBusinessException.class, () -> deduccionService.create(request));
        assertTrue(ex.getMessage().contains("al menos un porcentaje o monto fijo positivo"));
    }

    @Test
    void create_deberiaLanzarExcepcionSiPorcentajeMayorAMaximo() {
        DeduccionRequest request = mock(DeduccionRequest.class);
        when(request.porcentaje()).thenReturn(150.0);
        when(request.montoFijo()).thenReturn(null);
        when(request.nombre()).thenReturn("Salud");
        DeduccionBusinessException ex = assertThrows(DeduccionBusinessException.class, () -> deduccionService.create(request));
        assertTrue(ex.getMessage().contains("El porcentaje no puede ser mayor"));
    }

    @Test
    void create_deberiaLanzarExcepcionSiAfpSinPorcentaje() {
        DeduccionRequest request = mock(DeduccionRequest.class);
        when(request.porcentaje()).thenReturn(null);
        when(request.montoFijo()).thenReturn(100.0);
        when(request.nombre()).thenReturn("AFP");
        DeduccionBusinessException ex = assertThrows(DeduccionBusinessException.class, () -> deduccionService.create(request));
        assertTrue(ex.getMessage().contains("AFP deben tener un porcentaje definido"));
    }

    @Test
    void create_deberiaLanzarExcepcionSiMontoFijoNegativo() {
        DeduccionRequest request = mock(DeduccionRequest.class);
        when(request.porcentaje()).thenReturn(1.0); // valor positivo para saltar el primer if
        when(request.montoFijo()).thenReturn(-10.0);
        when(request.nombre()).thenReturn("Salud");
        DeduccionBusinessException ex = assertThrows(DeduccionBusinessException.class, () -> deduccionService.create(request));
        assertTrue(ex.getMessage().contains("El monto fijo no puede ser negativo"));
    }

    @Test
    void update_deberiaActualizarDeduccion() {
        DeduccionRequest request = mock(DeduccionRequest.class);
        Deduccion deduccion = mock(Deduccion.class);
        DeduccionDTO dto = mock(DeduccionDTO.class);
        when(request.porcentaje()).thenReturn(10.0);
        when(request.montoFijo()).thenReturn(null);
        when(request.nombre()).thenReturn("Salud");
        when(deduccionRepository.findById(1L)).thenReturn(Optional.of(deduccion));
        doNothing().when(deduccionMapper).updateEntityFromRequest(request, deduccion);
        when(deduccionRepository.save(deduccion)).thenReturn(deduccion);
        when(deduccionMapper.toDto(deduccion)).thenReturn(dto);
        Optional<DeduccionDTO> result = deduccionService.update(1L, request);
        assertTrue(result.isPresent());
        assertEquals(dto, result.get());
    }

    @Test
    void update_deberiaRetornarVacioSiNoExiste() {
        DeduccionRequest request = mock(DeduccionRequest.class);
        when(request.porcentaje()).thenReturn(10.0);
        when(request.montoFijo()).thenReturn(null);
        when(request.nombre()).thenReturn("Salud");
        when(deduccionRepository.findById(1L)).thenReturn(Optional.empty());
        Optional<DeduccionDTO> result = deduccionService.update(1L, request);
        assertTrue(result.isEmpty());
    }

    @Test
    void update_deberiaLanzarExcepcionSiSinPorcentajeNiMonto() {
        DeduccionRequest request = mock(DeduccionRequest.class);
        when(request.porcentaje()).thenReturn(null);
        when(request.montoFijo()).thenReturn(null);
        when(request.nombre()).thenReturn("Salud");
        DeduccionBusinessException ex = assertThrows(DeduccionBusinessException.class, () -> deduccionService.update(1L, request));
        assertTrue(ex.getMessage().contains("al menos un porcentaje o monto fijo positivo"));
    }

    @Test
    void update_deberiaLanzarExcepcionSiPorcentajeMayorAMaximo() {
        DeduccionRequest request = mock(DeduccionRequest.class);
        when(request.porcentaje()).thenReturn(150.0);
        when(request.montoFijo()).thenReturn(null);
        when(request.nombre()).thenReturn("Salud");
        DeduccionBusinessException ex = assertThrows(DeduccionBusinessException.class, () -> deduccionService.update(1L, request));
        assertTrue(ex.getMessage().contains("El porcentaje no puede ser mayor"));
    }

    @Test
    void update_deberiaLanzarExcepcionSiAfpSinPorcentaje() {
        DeduccionRequest request = mock(DeduccionRequest.class);
        when(request.porcentaje()).thenReturn(null);
        when(request.montoFijo()).thenReturn(100.0);
        when(request.nombre()).thenReturn("AFP");
        DeduccionBusinessException ex = assertThrows(DeduccionBusinessException.class, () -> deduccionService.update(1L, request));
        assertTrue(ex.getMessage().contains("AFP deben tener un porcentaje definido"));
    }

    @Test
    void update_deberiaLanzarExcepcionSiMontoFijoNegativo() {
        DeduccionRequest request = mock(DeduccionRequest.class);
        when(request.porcentaje()).thenReturn(1.0); // valor positivo para saltar el primer if
        when(request.montoFijo()).thenReturn(-10.0);
        when(request.nombre()).thenReturn("Salud");
        DeduccionBusinessException ex = assertThrows(DeduccionBusinessException.class, () -> deduccionService.update(1L, request));
        assertTrue(ex.getMessage().contains("El monto fijo no puede ser negativo"));
    }

    @Test
    void deleteById_deberiaEliminarDeduccion() {
        doNothing().when(deduccionRepository).deleteById(1L);
        deduccionService.deleteById(1L);
        verify(deduccionRepository).deleteById(1L);
    }
}
