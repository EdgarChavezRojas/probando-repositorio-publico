package org.example.apprrhh.boletaIngreso.application;

import org.example.apprrhh.boletaIngreso.application.dto.BoletaIngresoDTO;
import org.example.apprrhh.boletaIngreso.application.dto.BoletaIngresoRequest;
import org.example.apprrhh.boletaIngreso.application.mapper.BoletaIngresoMapper;
import org.example.apprrhh.boletaIngreso.domain.BoletaIngreso;
import org.example.apprrhh.boletaIngreso.domain.BoletaIngresoId;
import org.example.apprrhh.boletaIngreso.domain.BoletaIngresoRepository;
import org.example.apprrhh.boletaIngreso.infrastructure.BoletaIngresoException;
import org.example.apprrhh.boletaPago.domain.BoletaPago;
import org.example.apprrhh.boletaPago.domain.BoletaPagoRepository;
import org.example.apprrhh.empleado.domain.Empleado;
import org.example.apprrhh.ingresoEmpleado.domain.IngresoEmpleadoRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BoletaIngresoServiceTest {
    @Mock BoletaIngresoRepository repository;
    @Mock BoletaIngresoMapper mapper;
    @Mock BoletaPagoRepository boletaPagoRepository;
    @Mock IngresoEmpleadoRepository ingresoEmpleadoRepository;
    @InjectMocks BoletaIngresoService service;

    @Test
    void createShouldSaveAndReturnDTO() {
        BoletaIngresoRequest request = new BoletaIngresoRequest(1L, 2L, BigDecimal.TEN);
        BoletaIngresoId id = new BoletaIngresoId(1L, 2L);
        BoletaIngreso entity = mock(BoletaIngreso.class);
        BoletaIngresoDTO dto = mock(BoletaIngresoDTO.class);
        when(repository.existsById(id)).thenReturn(false);
        when(boletaPagoRepository.existsById(1L)).thenReturn(true);
        when(ingresoEmpleadoRepository.existsById(2L)).thenReturn(true);
        when(mapper.toEntity(request)).thenReturn(entity);
        when(repository.save(entity)).thenReturn(entity);
        when(mapper.toDTO(entity)).thenReturn(dto);
        BoletaIngresoDTO result = service.create(request);
        assertEquals(dto, result);
    }

    @Test
    void createShouldThrowIfDuplicate() {
        BoletaIngresoRequest request = new BoletaIngresoRequest(1L, 2L, BigDecimal.TEN);
        BoletaIngresoId id = new BoletaIngresoId(1L, 2L);
        when(repository.existsById(id)).thenReturn(true);
        when(boletaPagoRepository.existsById(1L)).thenReturn(true);
        when(ingresoEmpleadoRepository.existsById(2L)).thenReturn(true);
        assertThrows(BoletaIngresoException.class, () -> service.create(request));
    }

    @Test
    void createShouldThrowIfMontoNull() {
        BoletaIngresoRequest request = new BoletaIngresoRequest(1L, 2L, null);
        assertThrows(BoletaIngresoException.class, () -> service.create(request));
    }

    @Test
    void createShouldThrowIfBoletaNotFound() {
        BoletaIngresoRequest request = new BoletaIngresoRequest(1L, 2L, BigDecimal.TEN);
        when(boletaPagoRepository.existsById(1L)).thenReturn(false);
        assertThrows(BoletaIngresoException.class, () -> service.create(request));
    }

    @Test
    void createShouldThrowIfIngresoNotFound() {
        BoletaIngresoRequest request = new BoletaIngresoRequest(1L, 2L, BigDecimal.TEN);
        when(boletaPagoRepository.existsById(1L)).thenReturn(true);
        when(ingresoEmpleadoRepository.existsById(2L)).thenReturn(false);
        assertThrows(BoletaIngresoException.class, () -> service.create(request));
    }

    @Test
    void updateShouldUpdateMontoAndReturnDTO() {
        BoletaIngresoRequest request = new BoletaIngresoRequest(1L, 2L, BigDecimal.valueOf(20));
        BoletaIngresoId id = new BoletaIngresoId(1L, 2L);
        BoletaIngreso entity = mock(BoletaIngreso.class);
        BoletaIngresoDTO dto = mock(BoletaIngresoDTO.class);
        when(repository.findById(id)).thenReturn(Optional.of(entity));
        when(boletaPagoRepository.existsById(1L)).thenReturn(true);
        when(ingresoEmpleadoRepository.existsById(2L)).thenReturn(true);
        when(repository.save(entity)).thenReturn(entity);
        when(mapper.toDTO(entity)).thenReturn(dto);
        BoletaIngresoDTO result = service.update(1L, 2L, request);
        assertEquals(dto, result);
        verify(entity).setMonto(BigDecimal.valueOf(20));
    }

    @Test
    void updateShouldThrowIfNotFound() {
        BoletaIngresoRequest request = new BoletaIngresoRequest(1L, 2L, BigDecimal.valueOf(20));
        BoletaIngresoId id = new BoletaIngresoId(1L, 2L);
        when(repository.findById(id)).thenReturn(Optional.empty());
        when(boletaPagoRepository.existsById(1L)).thenReturn(true);
        when(ingresoEmpleadoRepository.existsById(2L)).thenReturn(true);
        assertThrows(BoletaIngresoException.class, () -> service.update(1L, 2L, request));
    }

    @Test
    void deleteShouldRemoveIfExists() {
        BoletaIngresoId id = new BoletaIngresoId(1L, 2L);
        when(repository.existsById(id)).thenReturn(true);
        service.delete(id);
        verify(repository).deleteById(id);
    }

    @Test
    void deleteShouldThrowIfNotFound() {
        BoletaIngresoId id = new BoletaIngresoId(1L, 2L);
        when(repository.existsById(id)).thenReturn(false);
        assertThrows(BoletaIngresoException.class, () -> service.delete(id));
    }

    @Test
    void getByIdShouldReturnDTO() {
        BoletaIngresoId id = new BoletaIngresoId(1L, 2L);
        BoletaIngreso entity = mock(BoletaIngreso.class);
        BoletaIngresoDTO dto = mock(BoletaIngresoDTO.class);
        when(repository.findById(id)).thenReturn(Optional.of(entity));
        when(mapper.toDTO(entity)).thenReturn(dto);
        BoletaIngresoDTO result = service.getById(id);
        assertEquals(dto, result);
    }

    @Test
    void getByIdShouldThrowIfNotFound() {
        BoletaIngresoId id = new BoletaIngresoId(1L, 2L);
        when(repository.findById(id)).thenReturn(Optional.empty());
        assertThrows(BoletaIngresoException.class, () -> service.getById(id));
    }

    @Test
    void getAllShouldReturnPageOfDTOs() {
        Pageable pageable = PageRequest.of(0, 10);
        BoletaIngreso entity = mock(BoletaIngreso.class);
        BoletaIngresoDTO dto = mock(BoletaIngresoDTO.class);
        Page<BoletaIngreso> page = new PageImpl<>(List.of(entity));
        when(repository.findAll(pageable)).thenReturn(page);
        when(mapper.toDTO(entity)).thenReturn(dto);
        Page<BoletaIngresoDTO> result = service.getAll(pageable);
        assertEquals(1, result.getTotalElements());
        assertEquals(dto, result.getContent().getFirst());
    }

    @Test
    void getByBoletaShouldReturnPageOfDTOs() {
        Pageable pageable = PageRequest.of(0, 10);
        BoletaIngreso entity = mock(BoletaIngreso.class);
        BoletaIngresoDTO dto = mock(BoletaIngresoDTO.class);
        Page<BoletaIngreso> page = new PageImpl<>(List.of(entity));
        when(repository.findByBoleta(1L, pageable)).thenReturn(page);
        when(mapper.toDTO(entity)).thenReturn(dto);
        Page<BoletaIngresoDTO> result = service.getByBoleta(1L, pageable);
        assertEquals(1, result.getTotalElements());
        assertEquals(dto, result.getContent().getFirst());
    }

    @Test
    void getByIngresoShouldReturnPageOfDTOs() {
        Pageable pageable = PageRequest.of(0, 10);
        BoletaIngreso entity = mock(BoletaIngreso.class);
        BoletaIngresoDTO dto = mock(BoletaIngresoDTO.class);
        Page<BoletaIngreso> page = new PageImpl<>(List.of(entity));
        when(repository.findByIngreso(2L, pageable)).thenReturn(page);
        when(mapper.toDTO(entity)).thenReturn(dto);
        Page<BoletaIngresoDTO> result = service.getByIngreso(2L, pageable);
        assertEquals(1, result.getTotalElements());
        assertEquals(dto, result.getContent().getFirst());
    }

    @Test
    void exportarBoletaIngresosPdfShouldReturnPdfBytes() {
        BoletaPago boletaPago = mock(BoletaPago.class);
        Empleado empleado = mock(Empleado.class);
        when(boletaPago.getIdBoletaPago()).thenReturn(1L);
        when(boletaPago.getEmpleado()).thenReturn(empleado);
        when(empleado.getPuesto()).thenReturn(mock(org.example.apprrhh.puesto.domain.Puesto.class));
        when(empleado.getNroDoc()).thenReturn("12345678");
        BoletaIngreso ingreso = mock(BoletaIngreso.class);
        when(ingreso.getBoletaPago()).thenReturn(boletaPago);
        when(ingreso.getIngresoEmpleado()).thenReturn(mock(org.example.apprrhh.ingresoEmpleado.domain.IngresoEmpleado.class));
        when(ingreso.getMonto()).thenReturn(BigDecimal.TEN);
        when(ingreso.getIngresoEmpleado().getTipoIngreso()).thenReturn(mock(org.example.apprrhh.tipoIngreso.domain.TipoIngreso.class));
        when(ingreso.getIngresoEmpleado().getTipoIngreso().getDescripcion()).thenReturn("BONO");
        when(repository.findAll()).thenReturn(List.of(ingreso));
        byte[] pdf = service.exportarBoletaIngresosPdf(1L);
        assertNotNull(pdf);
        assertTrue(pdf.length > 0);
    }

    @Test
    void exportarBoletaIngresosPdfShouldThrowIfNoIngresos() {
        when(repository.findAll()).thenReturn(Collections.emptyList());
        assertThrows(BoletaIngresoException.class, () -> service.exportarBoletaIngresosPdf(1L));
    }

    @Test
    void obtenerConsolidadoPorBoletaShouldReturnValue() {
        when(repository.obtenerConsolidadoPorBoleta(1L)).thenReturn(BigDecimal.TEN);
        BigDecimal result = service.obtenerConsolidadoPorBoleta(1L);
        assertEquals(BigDecimal.TEN, result);
    }

    @Test
    void obtenerConsolidadoPorBoletaShouldThrowIfIdInvalid() {
        assertThrows(BoletaIngresoException.class, () -> service.obtenerConsolidadoPorBoleta(null));
        assertThrows(BoletaIngresoException.class, () -> service.obtenerConsolidadoPorBoleta(0L));
    }

    @Test
    void obtenerConsolidadoPorIngresoShouldReturnValue() {
        when(repository.obtenerConsolidadoPorIngreso(2L)).thenReturn(BigDecimal.TEN);
        BigDecimal result = service.obtenerConsolidadoPorIngreso(2L);
        assertEquals(BigDecimal.TEN, result);
    }

    @Test
    void obtenerConsolidadoPorIngresoShouldThrowIfIdInvalid() {
        assertThrows(BoletaIngresoException.class, () -> service.obtenerConsolidadoPorIngreso(null));
        assertThrows(BoletaIngresoException.class, () -> service.obtenerConsolidadoPorIngreso(0L));
    }

    @Test
    void buscarPorMontoShouldReturnPage() {
        Pageable pageable = PageRequest.of(0, 10);
        BoletaIngreso entity = mock(BoletaIngreso.class);
        Page<BoletaIngreso> page = new PageImpl<>(List.of(entity));
        when(repository.findByMontoBetween(BigDecimal.ONE, BigDecimal.TEN, pageable)).thenReturn(page);
        Page<BoletaIngresoDTO> result = service.buscarPorMonto(BigDecimal.ONE, BigDecimal.TEN, pageable);
        assertEquals(1, result.getTotalElements());
    }

    @Test
    void buscarPorMontoShouldThrowIfInvalidRange() {
        Pageable pageable = PageRequest.of(0, 10);
        assertThrows(BoletaIngresoException.class, () -> service.buscarPorMonto(null, BigDecimal.TEN, pageable));
        assertThrows(BoletaIngresoException.class, () -> service.buscarPorMonto(BigDecimal.ONE, null, pageable));
        assertThrows(BoletaIngresoException.class, () -> service.buscarPorMonto(BigDecimal.TEN, BigDecimal.ONE, pageable));
    }

    @Test
    void buscarPorPeriodoShouldReturnPage() {
        Pageable pageable = PageRequest.of(0, 10);
        BoletaIngreso entity = mock(BoletaIngreso.class);
        Page<BoletaIngreso> page = new PageImpl<>(List.of(entity));
        LocalDate desde = LocalDate.of(2024, 1, 1);
        LocalDate hasta = LocalDate.of(2024, 12, 31);
        when(repository.findByPeriodo(desde, hasta, pageable)).thenReturn(page);
        Page<BoletaIngresoDTO> result = service.buscarPorPeriodo(desde, hasta, pageable);
        assertEquals(1, result.getTotalElements());
    }

    @Test
    void buscarPorPeriodoShouldThrowIfInvalidRange() {
        Pageable pageable = PageRequest.of(0, 10);
        LocalDate desde = LocalDate.of(2024, 12, 31);
        LocalDate hasta = LocalDate.of(2024, 1, 1);
        assertThrows(BoletaIngresoException.class, () -> service.buscarPorPeriodo(null, hasta, pageable));
        assertThrows(BoletaIngresoException.class, () -> service.buscarPorPeriodo(desde, null, pageable));
        assertThrows(BoletaIngresoException.class, () -> service.buscarPorPeriodo(desde, hasta, pageable));
    }

    @Test
    void buscarPorSucursalShouldReturnPage() {
        Pageable pageable = PageRequest.of(0, 10);
        BoletaIngreso entity = mock(BoletaIngreso.class);
        Page<BoletaIngreso> page = new PageImpl<>(List.of(entity));
        when(repository.findBySucursal(1L, pageable)).thenReturn(page);
        Page<BoletaIngresoDTO> result = service.buscarPorSucursal(1L, pageable);
        assertEquals(1, result.getTotalElements());
    }

    @Test
    void buscarPorSucursalShouldThrowIfIdInvalid() {
        Pageable pageable = PageRequest.of(0, 10);
        assertThrows(BoletaIngresoException.class, () -> service.buscarPorSucursal(null, pageable));
        assertThrows(BoletaIngresoException.class, () -> service.buscarPorSucursal(0L, pageable));
    }
}

