package org.example.apprrhh.reglasHorasExtra.application;

import org.example.apprrhh.reglasHorasExtra.application.dto.CalculoHorasExtraDTO;
import org.example.apprrhh.reglasHorasExtra.application.dto.CalculoRequest;
import org.example.apprrhh.reglasHorasExtra.application.dto.ReglaHorasExtraDTO;
import org.example.apprrhh.reglasHorasExtra.application.dto.ReglaHorasExtraRequest;
import org.example.apprrhh.reglasHorasExtra.application.mapper.ReglaHorasExtraMapper;
import org.example.apprrhh.reglasHorasExtra.domain.ReglaHorasExtra;
import org.example.apprrhh.reglasHorasExtra.domain.ReglaHorasExtraRepository;
import org.example.apprrhh.reglasHorasExtra.infrastructure.ReglaHorasExtraBusinessException;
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

class ReglaHorasExtraServiceTest {
    @Mock
    private ReglaHorasExtraRepository repository;
    @Mock
    private ReglaHorasExtraMapper mapper;
    @InjectMocks
    private ReglaHorasExtraService service;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testFindAll() {
        Pageable pageable = mock(Pageable.class);
        ReglaHorasExtra entity = mock(ReglaHorasExtra.class);
        ReglaHorasExtraDTO dto = mock(ReglaHorasExtraDTO.class);
        Page<ReglaHorasExtra> page = new PageImpl<>(Collections.singletonList(entity));
        when(repository.findAll(pageable)).thenReturn(page);
        when(mapper.toDto(entity)).thenReturn(dto);
        Page<ReglaHorasExtraDTO> result = service.findAll(pageable);
        assertEquals(1, result.getTotalElements());
        assertEquals(dto, result.getContent().getFirst());
    }

    @Test
    void testFindById_found() {
        ReglaHorasExtra entity = mock(ReglaHorasExtra.class);
        ReglaHorasExtraDTO dto = mock(ReglaHorasExtraDTO.class);
        when(repository.findById(1L)).thenReturn(Optional.of(entity));
        when(mapper.toDto(entity)).thenReturn(dto);
        Optional<ReglaHorasExtraDTO> result = service.findById(1L);
        assertTrue(result.isPresent());
        assertEquals(dto, result.get());
    }

    @Test
    void testFindById_notFound() {
        when(repository.findById(anyLong())).thenReturn(Optional.empty());
        Optional<ReglaHorasExtraDTO> result = service.findById(1L);
        assertTrue(result.isEmpty());
    }

    @Test
    void testCreate_ok() {
        ReglaHorasExtraRequest request = mock(ReglaHorasExtraRequest.class);
        when(request.umbralMin()).thenReturn(10);
        when(request.factor()).thenReturn(1.5);
        when(request.maxMinDiario()).thenReturn(60);
        when(request.diaTipo()).thenReturn("laboral");
        ReglaHorasExtra entity = mock(ReglaHorasExtra.class);
        ReglaHorasExtra saved = mock(ReglaHorasExtra.class);
        ReglaHorasExtraDTO dto = mock(ReglaHorasExtraDTO.class);
        when(mapper.toEntity(any(ReglaHorasExtraRequest.class))).thenReturn(entity);
        when(repository.save(entity)).thenReturn(saved);
        when(mapper.toDto(saved)).thenReturn(dto);
        when(repository.existsByDiaTipoIgnoreCase("laboral")).thenReturn(false);
        ReglaHorasExtraDTO result = service.create(request);
        assertEquals(dto, result);
    }

    @Test
    void testCreate_umbralNegativo() {
        ReglaHorasExtraRequest request = mock(ReglaHorasExtraRequest.class);
        when(request.umbralMin()).thenReturn(-1);
        when(request.factor()).thenReturn(1.5);
        when(request.maxMinDiario()).thenReturn(60);
        when(request.diaTipo()).thenReturn("laboral");
        assertThrows(ReglaHorasExtraBusinessException.class, () -> service.create(request));
    }

    @Test
    void testCreate_factorInvalido() {
        ReglaHorasExtraRequest request = mock(ReglaHorasExtraRequest.class);
        when(request.umbralMin()).thenReturn(10);
        when(request.factor()).thenReturn(1.0);
        when(request.maxMinDiario()).thenReturn(60);
        when(request.diaTipo()).thenReturn("laboral");
        assertThrows(ReglaHorasExtraBusinessException.class, () -> service.create(request));
    }

    @Test
    void testCreate_maxMenorUmbral() {
        ReglaHorasExtraRequest request = mock(ReglaHorasExtraRequest.class);
        when(request.umbralMin()).thenReturn(30);
        when(request.factor()).thenReturn(1.5);
        when(request.maxMinDiario()).thenReturn(20);
        when(request.diaTipo()).thenReturn("laboral");
        assertThrows(ReglaHorasExtraBusinessException.class, () -> service.create(request));
    }

    @Test
    void testCreate_tipoDiaInvalido() {
        ReglaHorasExtraRequest request = mock(ReglaHorasExtraRequest.class);
        when(request.umbralMin()).thenReturn(10);
        when(request.factor()).thenReturn(1.5);
        when(request.maxMinDiario()).thenReturn(60);
        when(request.diaTipo()).thenReturn("sabado");
        assertThrows(ReglaHorasExtraBusinessException.class, () -> service.create(request));
    }

    @Test
    void testCreate_reglaYaExiste() {
        ReglaHorasExtraRequest request = mock(ReglaHorasExtraRequest.class);
        when(request.umbralMin()).thenReturn(10);
        when(request.factor()).thenReturn(1.5);
        when(request.maxMinDiario()).thenReturn(60);
        when(request.diaTipo()).thenReturn("laboral");
        when(repository.existsByDiaTipoIgnoreCase("laboral")).thenReturn(true);
        assertThrows(ReglaHorasExtraBusinessException.class, () -> service.create(request));
    }

    @Test
    void testUpdate_found() {
        ReglaHorasExtraRequest request = mock(ReglaHorasExtraRequest.class);
        when(request.umbralMin()).thenReturn(10);
        when(request.factor()).thenReturn(1.5);
        when(request.maxMinDiario()).thenReturn(60);
        when(request.diaTipo()).thenReturn("laboral");
        ReglaHorasExtra entity = mock(ReglaHorasExtra.class);
        ReglaHorasExtra updated = mock(ReglaHorasExtra.class);
        ReglaHorasExtraDTO dto = mock(ReglaHorasExtraDTO.class);
        when(repository.findById(1L)).thenReturn(Optional.of(entity));
        doNothing().when(mapper).updateEntityFromRequest(request, entity);
        when(repository.save(entity)).thenReturn(updated);
        when(mapper.toDto(updated)).thenReturn(dto);
        Optional<ReglaHorasExtraDTO> result = service.update(1L, request);
        assertTrue(result.isPresent());
        assertEquals(dto, result.get());
    }

    @Test
    void testUpdate_notFound() {
        ReglaHorasExtraRequest request = mock(ReglaHorasExtraRequest.class);
        when(request.umbralMin()).thenReturn(10);
        when(request.factor()).thenReturn(1.5);
        when(request.maxMinDiario()).thenReturn(60);
        when(request.diaTipo()).thenReturn("laboral");
        when(repository.findById(1L)).thenReturn(Optional.empty());
        Optional<ReglaHorasExtraDTO> result = service.update(1L, request);
        assertTrue(result.isEmpty());
    }

    @Test
    void testDeleteById() {
        doNothing().when(repository).deleteById(1L);
        service.deleteById(1L);
        verify(repository).deleteById(1L);
    }

    @Test
    void testFindByDiaTipo_found() {
        ReglaHorasExtra entity = mock(ReglaHorasExtra.class);
        ReglaHorasExtraDTO dto = mock(ReglaHorasExtraDTO.class);
        when(repository.findByDiaTipoIgnoreCase("laboral")).thenReturn(Optional.of(entity));
        when(mapper.toDto(entity)).thenReturn(dto);
        ReglaHorasExtraDTO result = service.findByDiaTipo("laboral");
        assertEquals(dto, result);
    }

    @Test
    void testFindByDiaTipo_notFound() {
        when(repository.findByDiaTipoIgnoreCase("laboral")).thenReturn(Optional.empty());
        assertThrows(ReglaHorasExtraBusinessException.class, () -> service.findByDiaTipo("laboral"));
    }

    @Test
    void testCalcularPago_ok() {
        CalculoRequest request = mock(CalculoRequest.class);
        when(request.diaTipo()).thenReturn("laboral");
        when(request.minutosTrabajados()).thenReturn(70);
        when(request.salarioHora()).thenReturn(20.0);
        ReglaHorasExtra regla = mock(ReglaHorasExtra.class);
        when(repository.findByDiaTipoIgnoreCase("laboral")).thenReturn(Optional.of(regla));
        when(regla.getUmbralMin()).thenReturn(10);
        when(regla.getMaxMinDiario()).thenReturn(60);
        when(regla.getFactor()).thenReturn(1.5);
        ReglaHorasExtraDTO dto = mock(ReglaHorasExtraDTO.class);
        when(mapper.toDto(regla)).thenReturn(dto);
        CalculoHorasExtraDTO result = service.calcularPago(request);
        assertEquals(60, result.minutosExtra());
        assertEquals(1.5, result.factorAplicado());
        assertEquals(30.0, result.pagoExtra());
        assertEquals(dto, result.reglaAplicada());
    }

    @Test
    void testCalcularPago_noRegla() {
        CalculoRequest request = mock(CalculoRequest.class);
        when(request.diaTipo()).thenReturn("laboral");
        when(repository.findByDiaTipoIgnoreCase("laboral")).thenReturn(Optional.empty());
        assertThrows(ReglaHorasExtraBusinessException.class, () -> service.calcularPago(request));
    }

    @Test
    void testObtenerMinutosExtra_ok() {
        ReglaHorasExtra regla = mock(ReglaHorasExtra.class);
        when(repository.findById(1L)).thenReturn(Optional.of(regla));
        when(regla.getUmbralMin()).thenReturn(10);
        when(regla.getMaxMinDiario()).thenReturn(60);
        int result = service.obtenerMinutosExtra(80, 1L);
        assertEquals(60, result);
    }

    @Test
    void testObtenerMinutosExtra_noRegla() {
        when(repository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(ReglaHorasExtraBusinessException.class, () -> service.obtenerMinutosExtra(80, 1L));
    }
}
