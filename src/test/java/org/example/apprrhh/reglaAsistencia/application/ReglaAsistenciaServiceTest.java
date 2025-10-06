package org.example.apprrhh.reglaAsistencia.application;

import org.example.apprrhh.reglaAsistencia.application.dto.ReglaAsistenciaDTO;
import org.example.apprrhh.reglaAsistencia.application.dto.ReglaAsistenciaRequest;
import org.example.apprrhh.reglaAsistencia.application.mapper.ReglaAsistenciaMapper;
import org.example.apprrhh.reglaAsistencia.domain.ReglaAsistencia;
import org.example.apprrhh.reglaAsistencia.domain.ReglaAsistenciaRepository;
import org.example.apprrhh.reglaAsistencia.domain.ResultadoAsistencia;
import org.example.apprrhh.reglaAsistencia.infrastructure.ReglaAsistenciaException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.time.LocalTime;
import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class ReglaAsistenciaServiceTest {
    @Mock
    private ReglaAsistenciaRepository repository;
    @Mock
    private ReglaAsistenciaMapper mapper;
    @InjectMocks
    private ReglaAsistenciaService service;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testCreate_ok() {
        ReglaAsistenciaRequest request = mock(ReglaAsistenciaRequest.class);
        when(request.toleranciaMin()).thenReturn(5);
        when(request.descTardiaFormulaJson()).thenReturn("{\"minutosTarde\":10}");
        when(request.descFaltaFormulaJson()).thenReturn("{\"minutosFalta\":20}");
        ReglaAsistencia entity = mock(ReglaAsistencia.class);
        ReglaAsistencia saved = mock(ReglaAsistencia.class);
        ReglaAsistenciaDTO dto = mock(ReglaAsistenciaDTO.class);
        when(mapper.toEntity(any(ReglaAsistenciaRequest.class))).thenReturn(entity);
        when(repository.save(entity)).thenReturn(saved);
        when(mapper.toDto(saved)).thenReturn(dto);
        ReglaAsistenciaDTO result = service.create(request);
        assertEquals(dto, result);
    }

    @Test
    void testCreate_toleranciaNegativa() {
        ReglaAsistenciaRequest request = mock(ReglaAsistenciaRequest.class);
        when(request.toleranciaMin()).thenReturn(-1);
        when(request.descTardiaFormulaJson()).thenReturn("{\"minutosTarde\":10}");
        when(request.descFaltaFormulaJson()).thenReturn("{\"minutosFalta\":20}");
        assertThrows(IllegalArgumentException.class, () -> service.create(request));
    }

    @Test
    void testCreate_formulaTardiaVacia() {
        ReglaAsistenciaRequest request = mock(ReglaAsistenciaRequest.class);
        when(request.toleranciaMin()).thenReturn(5);
        when(request.descTardiaFormulaJson()).thenReturn("");
        when(request.descFaltaFormulaJson()).thenReturn("{\"minutosFalta\":20}");
        assertThrows(IllegalArgumentException.class, () -> service.create(request));
    }

    @Test
    void testListAll() {
        Pageable pageable = mock(Pageable.class);
        ReglaAsistencia entity = mock(ReglaAsistencia.class);
        ReglaAsistenciaDTO dto = mock(ReglaAsistenciaDTO.class);
        Page<ReglaAsistencia> page = new PageImpl<>(Collections.singletonList(entity));
        when(repository.findAll(pageable)).thenReturn(page);
        when(mapper.toDto(entity)).thenReturn(dto);
        Page<ReglaAsistenciaDTO> result = service.listAll(pageable);
        assertEquals(1, result.getTotalElements());
        assertEquals(dto, result.getContent().getFirst());
    }

    @Test
    void testFindById_found() {
        ReglaAsistencia entity = mock(ReglaAsistencia.class);
        ReglaAsistenciaDTO dto = mock(ReglaAsistenciaDTO.class);
        when(repository.findById(1L)).thenReturn(Optional.of(entity));
        when(mapper.toDto(entity)).thenReturn(dto);
        ReglaAsistenciaDTO result = service.findById(1L);
        assertEquals(dto, result);
    }

    @Test
    void testFindById_notFound() {
        when(repository.findById(anyLong())).thenReturn(Optional.empty());
        assertThrows(ReglaAsistenciaException.class, () -> service.findById(1L));
    }

    @Test
    void testUpdate_ok() {
        ReglaAsistenciaRequest request = mock(ReglaAsistenciaRequest.class);
        when(request.toleranciaMin()).thenReturn(5);
        when(request.descTardiaFormulaJson()).thenReturn("{\"minutosTarde\":10}");
        when(request.descFaltaFormulaJson()).thenReturn("{\"minutosFalta\":20}");
        when(request.politicaAusenciaJson()).thenReturn("{}");
        ReglaAsistencia entity = mock(ReglaAsistencia.class);
        ReglaAsistencia saved = mock(ReglaAsistencia.class);
        ReglaAsistenciaDTO dto = mock(ReglaAsistenciaDTO.class);
        when(repository.findById(1L)).thenReturn(Optional.of(entity));
        when(repository.save(entity)).thenReturn(saved);
        when(mapper.toDto(saved)).thenReturn(dto);
        ReglaAsistenciaDTO result = service.update(1L, request);
        assertEquals(dto, result);
        verify(entity).setToleranciaMin(5);
        verify(entity).setDescTardiaFormulaJson("{\"minutosTarde\":10}");
        verify(entity).setDescFaltaFormulaJson("{\"minutosFalta\":20}");
        verify(entity).setPoliticaAusenciaJson("{}");
    }

    @Test
    void testUpdate_notFound() {
        ReglaAsistenciaRequest request = mock(ReglaAsistenciaRequest.class);
        when(request.toleranciaMin()).thenReturn(5);
        when(request.descTardiaFormulaJson()).thenReturn("{\"minutosTarde\":10}");
        when(request.descFaltaFormulaJson()).thenReturn("{\"minutosFalta\":20}");
        when(request.politicaAusenciaJson()).thenReturn("{}");
        when(repository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(ReglaAsistenciaException.class, () -> service.update(1L, request));
    }

    @Test
    void testDelete_ok() {
        ReglaAsistencia entity = mock(ReglaAsistencia.class);
        when(repository.findById(1L)).thenReturn(Optional.of(entity));
        doNothing().when(repository).deleteById(1L);
        service.delete(1L);
        verify(repository).deleteById(1L);
    }

    @Test
    void testDelete_notFound() {
        when(repository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(ReglaAsistenciaException.class, () -> service.delete(1L));
    }

    @Test
    void testEvaluarAsistencia_aTiempo() {
        ReglaAsistencia entity = mock(ReglaAsistencia.class);
        when(repository.findById(1L)).thenReturn(Optional.of(entity));
        when(entity.getToleranciaMin()).thenReturn(10);
        when(entity.getDescTardiaFormulaJson()).thenReturn("{\"minutosTarde\":15}");
        when(entity.getDescFaltaFormulaJson()).thenReturn("{\"minutosFalta\":30}");
        LocalTime horaEsperada = LocalTime.of(8, 0);
        LocalTime horaMarcacion = LocalTime.of(8, 5);
        ResultadoAsistencia result = service.evaluarAsistencia(1L, horaEsperada, horaMarcacion);
        assertEquals(ResultadoAsistencia.A_TIEMPO, result);
    }

    @Test
    void testEvaluarAsistencia_tardanza() {
        ReglaAsistencia entity = mock(ReglaAsistencia.class);
        when(repository.findById(1L)).thenReturn(Optional.of(entity));
        when(entity.getToleranciaMin()).thenReturn(5);
        when(entity.getDescTardiaFormulaJson()).thenReturn("{\"minutosTarde\":10}");
        when(entity.getDescFaltaFormulaJson()).thenReturn("{\"minutosFalta\":30}");
        LocalTime horaEsperada = LocalTime.of(8, 0);
        LocalTime horaMarcacion = LocalTime.of(8, 20);
        ResultadoAsistencia result = service.evaluarAsistencia(1L, horaEsperada, horaMarcacion);
        assertEquals(ResultadoAsistencia.TARDANZA, result);
    }

    @Test
    void testEvaluarAsistencia_falta() {
        ReglaAsistencia entity = mock(ReglaAsistencia.class);
        when(repository.findById(1L)).thenReturn(Optional.of(entity));
        when(entity.getToleranciaMin()).thenReturn(5);
        when(entity.getDescTardiaFormulaJson()).thenReturn("{\"minutosTarde\":10}");
        when(entity.getDescFaltaFormulaJson()).thenReturn("{\"minutosFalta\":15}");
        LocalTime horaEsperada = LocalTime.of(8, 0);
        LocalTime horaMarcacion = LocalTime.of(8, 20);
        ResultadoAsistencia result = service.evaluarAsistencia(1L, horaEsperada, horaMarcacion);
        assertEquals(ResultadoAsistencia.FALTA, result);
    }

    @Test
    void testEvaluarAsistencia_reglaNoEncontrada() {
        when(repository.findById(anyLong())).thenReturn(Optional.empty());
        assertThrows(ReglaAsistenciaException.class, () -> service.evaluarAsistencia(1L, LocalTime.now(), LocalTime.now()));
    }

    @Test
    void testCalcularMinutosTardanza_sinTardanza() {
        ReglaAsistencia entity = mock(ReglaAsistencia.class);
        when(repository.findById(1L)).thenReturn(Optional.of(entity));
        when(entity.getToleranciaMin()).thenReturn(10);
        LocalTime horaEsperada = LocalTime.of(8, 0);
        LocalTime horaMarcacion = LocalTime.of(8, 5);
        int result = service.calcularMinutosTardanza(1L, horaEsperada, horaMarcacion);
        assertEquals(0, result);
    }

    @Test
    void testCalcularMinutosTardanza_conTardanza() {
        ReglaAsistencia entity = mock(ReglaAsistencia.class);
        when(repository.findById(1L)).thenReturn(Optional.of(entity));
        when(entity.getToleranciaMin()).thenReturn(5);
        LocalTime horaEsperada = LocalTime.of(8, 0);
        LocalTime horaMarcacion = LocalTime.of(8, 20);
        int result = service.calcularMinutosTardanza(1L, horaEsperada, horaMarcacion);
        assertEquals(15, result);
    }

    @Test
    void testCalcularMinutosTardanza_reglaNoEncontrada() {
        when(repository.findById(anyLong())).thenReturn(Optional.empty());
        assertThrows(ReglaAsistenciaException.class, () -> service.calcularMinutosTardanza(1L, LocalTime.now(), LocalTime.now()));
    }
}
