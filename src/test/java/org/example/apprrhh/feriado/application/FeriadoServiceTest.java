package org.example.apprrhh.feriado.application;

import org.example.apprrhh.feriado.application.dto.FeriadoDTO;
import org.example.apprrhh.feriado.application.dto.FeriadoRequest;
import org.example.apprrhh.feriado.application.mapper.FeriadoMapper;
import org.example.apprrhh.feriado.domain.Feriado;
import org.example.apprrhh.feriado.domain.FeriadoRepository;
import org.example.apprrhh.feriado.infrastructure.FeriadoBusinessException;
import org.example.apprrhh.sucursal.domain.Sucursal;
import org.example.apprrhh.sucursal.domain.SucursalRepository;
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
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class FeriadoServiceTest {
    @Mock
    private FeriadoRepository feriadoRepository;
    @Mock
    private FeriadoMapper feriadoMapper;
    @Mock
    private SucursalRepository sucursalRepository;
    @InjectMocks
    private FeriadoService feriadoService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        feriadoService = new FeriadoService(feriadoRepository, feriadoMapper, sucursalRepository);
    }

    @Test
    void findAll_deberiaRetornarPagina() {
        Pageable pageable = PageRequest.of(0, 10);
        Feriado feriado = mock(Feriado.class);
        FeriadoDTO dto = mock(FeriadoDTO.class);
        when(feriadoRepository.findAll(pageable)).thenReturn(new PageImpl<>(List.of(feriado)));
        when(feriadoMapper.toDto(feriado)).thenReturn(dto);
        Page<FeriadoDTO> result = feriadoService.findAll(pageable);
        assertEquals(1, result.getTotalElements());
        assertEquals(dto, result.getContent().getFirst());
    }

    @Test
    void findById_deberiaRetornarDTO() {
        Feriado feriado = mock(Feriado.class);
        FeriadoDTO dto = mock(FeriadoDTO.class);
        when(feriadoRepository.findById(1L)).thenReturn(Optional.of(feriado));
        when(feriadoMapper.toDto(feriado)).thenReturn(dto);
        Optional<FeriadoDTO> result = feriadoService.findById(1L);
        assertTrue(result.isPresent());
        assertEquals(dto, result.get());
    }

    @Test
    void create_deberiaCrearFeriadoPorPais() {
        FeriadoRequest request = mock(FeriadoRequest.class);
        when(request.fecha()).thenReturn(LocalDate.of(2025, 9, 12));
        when(request.pais()).thenReturn("PE");
        when(request.sucursalId()).thenReturn(null);
        Feriado feriado = mock(Feriado.class);
        FeriadoDTO dto = mock(FeriadoDTO.class);
        when(feriadoMapper.toEntity(any(FeriadoRequest.class))).thenReturn(feriado);
        when(feriadoRepository.existsByPaisAndFecha("PE", LocalDate.of(2025, 9, 12))).thenReturn(false);
        when(feriadoRepository.save(any(Feriado.class))).thenReturn(feriado);
        when(feriadoMapper.toDto(feriado)).thenReturn(dto);
        FeriadoDTO result = feriadoService.create(request);
        verify(feriadoRepository).save(feriado);
        assertEquals(dto, result);
    }

    @Test
    void create_deberiaCrearFeriadoPorSucursal() {
        FeriadoRequest request = mock(FeriadoRequest.class);
        when(request.fecha()).thenReturn(LocalDate.of(2025, 9, 12));
        when(request.pais()).thenReturn(null);
        when(request.sucursalId()).thenReturn(2L);
        Feriado feriado = mock(Feriado.class);
        FeriadoDTO dto = mock(FeriadoDTO.class);
        Sucursal sucursal = mock(Sucursal.class);
        when(feriadoMapper.toEntity(any(FeriadoRequest.class))).thenReturn(feriado);
        when(feriadoRepository.existsBySucursalIdAndFecha(2L, LocalDate.of(2025, 9, 12))).thenReturn(false);
        when(sucursalRepository.findById(2L)).thenReturn(Optional.of(sucursal));
        when(feriadoRepository.save(any(Feriado.class))).thenReturn(feriado);
        when(feriadoMapper.toDto(feriado)).thenReturn(dto);
        FeriadoDTO result = feriadoService.create(request);
        verify(feriado).setSucursal(sucursal);
        verify(feriadoRepository).save(feriado);
        assertEquals(dto, result);
    }

    @Test
    void create_deberiaLanzarExcepcionSiFechaInvalida() {
        FeriadoRequest request = mock(FeriadoRequest.class);
        when(request.fecha()).thenReturn(LocalDate.of(1999, 12, 31));
        when(request.pais()).thenReturn("PE");
        when(request.sucursalId()).thenReturn(null);
        assertThrows(FeriadoBusinessException.class, () -> feriadoService.create(request));
    }

    @Test
    void create_deberiaLanzarExcepcionSiPaisYSucursal() {
        FeriadoRequest request = mock(FeriadoRequest.class);
        when(request.fecha()).thenReturn(LocalDate.of(2025, 9, 12));
        when(request.pais()).thenReturn("PE");
        when(request.sucursalId()).thenReturn(2L);
        assertThrows(FeriadoBusinessException.class, () -> feriadoService.create(request));
    }

    @Test
    void create_deberiaLanzarExcepcionSiNingunoPaisSucursal() {
        FeriadoRequest request = mock(FeriadoRequest.class);
        when(request.fecha()).thenReturn(LocalDate.of(2025, 9, 12));
        when(request.pais()).thenReturn(null);
        when(request.sucursalId()).thenReturn(null);
        assertThrows(FeriadoBusinessException.class, () -> feriadoService.create(request));
    }

    @Test
    void create_deberiaLanzarExcepcionSiFeriadoDuplicadoPais() {
        FeriadoRequest request = mock(FeriadoRequest.class);
        when(request.fecha()).thenReturn(LocalDate.of(2025, 9, 12));
        when(request.pais()).thenReturn("PE");
        when(request.sucursalId()).thenReturn(null);
        when(feriadoRepository.existsByPaisAndFecha("PE", LocalDate.of(2025, 9, 12))).thenReturn(true);
        assertThrows(FeriadoBusinessException.class, () -> feriadoService.create(request));
    }

    @Test
    void create_deberiaLanzarExcepcionSiFeriadoDuplicadoSucursal() {
        FeriadoRequest request = mock(FeriadoRequest.class);
        when(request.fecha()).thenReturn(LocalDate.of(2025, 9, 12));
        when(request.pais()).thenReturn(null);
        when(request.sucursalId()).thenReturn(2L);
        when(feriadoRepository.existsBySucursalIdAndFecha(2L, LocalDate.of(2025, 9, 12))).thenReturn(true);
        assertThrows(FeriadoBusinessException.class, () -> feriadoService.create(request));
    }

    @Test
    void create_deberiaLanzarExcepcionSiSucursalNoExiste() {
        FeriadoRequest request = mock(FeriadoRequest.class);
        when(request.fecha()).thenReturn(LocalDate.of(2025, 9, 12));
        when(request.pais()).thenReturn(null);
        when(request.sucursalId()).thenReturn(2L);
        when(feriadoRepository.existsBySucursalIdAndFecha(2L, LocalDate.of(2025, 9, 12))).thenReturn(false);
        when(sucursalRepository.findById(2L)).thenReturn(Optional.empty());
        assertThrows(FeriadoBusinessException.class, () -> feriadoService.create(request));
    }

    @Test
    void update_deberiaActualizarFeriado() {
        FeriadoRequest request = mock(FeriadoRequest.class);
        when(request.fecha()).thenReturn(LocalDate.of(2025, 9, 12));
        when(request.pais()).thenReturn("PE");
        when(request.sucursalId()).thenReturn(null);
        Feriado feriado = mock(Feriado.class);
        FeriadoDTO dto = mock(FeriadoDTO.class);
        when(feriadoRepository.findById(1L)).thenReturn(Optional.of(feriado));
        when(feriadoRepository.save(feriado)).thenReturn(feriado);
        when(feriadoMapper.toDto(feriado)).thenReturn(dto);
        Optional<FeriadoDTO> result = feriadoService.update(1L, request);
        assertTrue(result.isPresent());
        assertEquals(dto, result.get());
    }

    @Test
    void update_deberiaLanzarExcepcionSiSucursalNoExiste() {
        FeriadoRequest request = mock(FeriadoRequest.class);
        when(request.fecha()).thenReturn(LocalDate.of(2025, 9, 12));
        when(request.pais()).thenReturn(null);
        when(request.sucursalId()).thenReturn(2L);
        Feriado feriado = mock(Feriado.class);
        when(feriadoRepository.findById(1L)).thenReturn(Optional.of(feriado));
        when(sucursalRepository.findById(2L)).thenReturn(Optional.empty());
        assertThrows(FeriadoBusinessException.class, () -> feriadoService.update(1L, request));
    }

    @Test
    void deleteById_deberiaEliminarFeriado() {
        feriadoService.deleteById(1L);
        verify(feriadoRepository).deleteById(1L);
    }

    @Test
    void findByPais_deberiaRetornarPagina() {
        Pageable pageable = PageRequest.of(0, 10);
        Feriado feriado = mock(Feriado.class);
        FeriadoDTO dto = mock(FeriadoDTO.class);
        when(feriadoRepository.findByPais("PE", pageable)).thenReturn(new PageImpl<>(List.of(feriado)));
        when(feriadoMapper.toDto(feriado)).thenReturn(dto);
        Page<FeriadoDTO> result = feriadoService.findByPais("PE", pageable);
        assertEquals(1, result.getTotalElements());
        assertEquals(dto, result.getContent().getFirst());
    }

    @Test
    void findBySucursalId_deberiaRetornarPagina() {
        Pageable pageable = PageRequest.of(0, 10);
        Feriado feriado = mock(Feriado.class);
        FeriadoDTO dto = mock(FeriadoDTO.class);
        when(feriadoRepository.findBySucursalId(2L, pageable)).thenReturn(new PageImpl<>(List.of(feriado)));
        when(feriadoMapper.toDto(feriado)).thenReturn(dto);
        Page<FeriadoDTO> result = feriadoService.findBySucursalId(2L, pageable);
        assertEquals(1, result.getTotalElements());
        assertEquals(dto, result.getContent().getFirst());
    }

    @Test
    void esDiaFeriado_deberiaRetornarTruePorPais() {
        when(feriadoRepository.existsByPaisAndFecha("PE", LocalDate.of(2025, 9, 12))).thenReturn(true);
        boolean result = feriadoService.esDiaFeriado(LocalDate.of(2025, 9, 12), "PE", null);
        assertTrue(result);
    }

    @Test
    void esDiaFeriado_deberiaRetornarTruePorSucursal() {
        when(feriadoRepository.existsBySucursalIdAndFecha(2L, LocalDate.of(2025, 9, 12))).thenReturn(true);
        boolean result = feriadoService.esDiaFeriado(LocalDate.of(2025, 9, 12), null, 2L);
        assertTrue(result);
    }

    @Test
    void esDiaFeriado_deberiaRetornarFalseSiNoHayCoincidencia() {
        boolean result = feriadoService.esDiaFeriado(LocalDate.of(2025, 9, 12), null, null);
        assertFalse(result);
    }

    @Test
    void byRango_deberiaRetornarPagina() {
        Pageable pageable = PageRequest.of(0, 10);
        Feriado feriado = mock(Feriado.class);
        FeriadoDTO dto = mock(FeriadoDTO.class);
        when(feriadoRepository.byRango(LocalDate.of(2025, 9, 1), LocalDate.of(2025, 9, 30), pageable)).thenReturn(new PageImpl<>(List.of(feriado)));
        when(feriadoMapper.toDto(feriado)).thenReturn(dto);
        Page<FeriadoDTO> result = feriadoService.byRango(LocalDate.of(2025, 9, 1), LocalDate.of(2025, 9, 30), pageable);
        assertEquals(1, result.getTotalElements());
        assertEquals(dto, result.getContent().getFirst());
    }
}
