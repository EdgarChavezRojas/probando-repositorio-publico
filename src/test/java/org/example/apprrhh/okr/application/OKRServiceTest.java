package org.example.apprrhh.okr.application;

import org.example.apprrhh.evaluacionDesempeno.domain.EvaluacionDesempeno;
import org.example.apprrhh.evaluacionDesempeno.domain.EvaluacionDesempenoRepository;
import org.example.apprrhh.okr.application.dto.*;
import org.example.apprrhh.okr.application.mapper.OKRMapper;
import org.example.apprrhh.okr.domain.OKR;
import org.example.apprrhh.okr.domain.OKRRepository;
import org.example.apprrhh.okr.infrastructure.OkrException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class OKRServiceTest {
    @Mock OKRRepository repository;
    @Mock EvaluacionDesempenoRepository evaluacionRepo;
    @Mock OKRMapper mapper;
    OKRService service;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        service = new OKRService(repository, evaluacionRepo, mapper);
    }

    @Test
    void crear_deberiaCrearOKR() {
        OKRDTO req = mock(OKRDTO.class);
        EvaluacionDesempeno eval = mock(EvaluacionDesempeno.class);
        OKR entity = mock(OKR.class);
        OKRDTO dto = mock(OKRDTO.class);
        when(req.idEvaluacion()).thenReturn(1L);
        when(req.kpi()).thenReturn("KPI1");
        when(req.objetivo()).thenReturn("Obj");
        when(req.meta()).thenReturn(10.0);
        when(req.resultado()).thenReturn(5.0);
        when(evaluacionRepo.findById(1L)).thenReturn(Optional.of(eval));
        when(repository.existsByEvaluacionAndKpi(1L, "KPI1")).thenReturn(false);
        when(mapper.toEntity(req)).thenReturn(entity);
        when(mapper.toDTO(any())).thenReturn(dto);
        when(repository.save(entity)).thenReturn(entity);
        OKRDTO result = service.crear(req);
        assertEquals(dto, result);
        verify(entity).setEvaluacion(eval);
        verify(repository).save(entity);
    }

    @Test
    void crear_deberiaLanzarExcepcionSiEvaluacionNoExiste() {
        OKRDTO req = mock(OKRDTO.class);
        when(req.idEvaluacion()).thenReturn(1L);
        when(req.kpi()).thenReturn("KPI1");
        when(req.objetivo()).thenReturn("Obj");
        when(req.meta()).thenReturn(10.0);
        when(evaluacionRepo.findById(1L)).thenReturn(Optional.empty());
        assertThrows(OkrException.class, () -> service.crear(req));
    }

    @Test
    void crear_deberiaLanzarExcepcionSiKPIYaExiste() {
        OKRDTO req = mock(OKRDTO.class);
        when(req.idEvaluacion()).thenReturn(1L);
        when(req.kpi()).thenReturn("KPI1");
        when(req.objetivo()).thenReturn("Obj");
        when(req.meta()).thenReturn(10.0);
        when(evaluacionRepo.findById(1L)).thenReturn(Optional.of(mock(EvaluacionDesempeno.class)));
        when(repository.existsByEvaluacionAndKpi(1L, "KPI1")).thenReturn(true);
        assertThrows(OkrException.class, () -> service.crear(req));
    }

    @Test
    void obtener_deberiaRetornarOKR() {
        OKR entity = mock(OKR.class);
        OKRDTO dto = mock(OKRDTO.class);
        when(repository.findById(1L)).thenReturn(Optional.of(entity));
        when(mapper.toDTO(entity)).thenReturn(dto);
        assertEquals(dto, service.obtener(1L));
    }

    @Test
    void obtener_deberiaLanzarExcepcionSiNoExiste() {
        when(repository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(OkrException.class, () -> service.obtener(1L));
    }

    @Test
    void listarPorEvaluacion_deberiaRetornarPagina() {
        OKR entity = mock(OKR.class);
        OKRDTO dto = mock(OKRDTO.class);
        Pageable pageable = PageRequest.of(0, 10);
        Page<OKR> page = new PageImpl<>(List.of(entity));
        when(repository.findByEvaluacion(1L, pageable)).thenReturn(page);
        when(mapper.toDTO(entity)).thenReturn(dto);
        Page<OKRDTO> result = service.listarPorEvaluacion(1L, pageable);
        assertEquals(1, result.getTotalElements());
        assertEquals(dto, result.getContent().getFirst());
    }

    @Test
    void actualizar_deberiaActualizarOKR() {
        OKRDTO req = mock(OKRDTO.class);
        OKR existente = mock(OKR.class);
        EvaluacionDesempeno nuevaEval = mock(EvaluacionDesempeno.class);
        OKRDTO dto = mock(OKRDTO.class);
        when(repository.findById(1L)).thenReturn(Optional.of(existente));
        when(req.idEvaluacion()).thenReturn(2L);
        when(req.kpi()).thenReturn("KPI2");
        when(req.objetivo()).thenReturn("Obj2");
        when(req.meta()).thenReturn(20.0);
        when(evaluacionRepo.findById(2L)).thenReturn(Optional.of(nuevaEval));
        when(repository.existsByEvaluacionAndKpi(2L, "KPI2")).thenReturn(false);
        when(mapper.toDTO(any())).thenReturn(dto);
        when(repository.save(existente)).thenReturn(existente);
        when(existente.getEvaluacion()).thenReturn(mock(EvaluacionDesempeno.class));
        when(existente.getKpi()).thenReturn("KPI1");
        doNothing().when(mapper).updateFromDto(req, existente);
        OKRDTO result = service.actualizar(1L, req);
        assertEquals(dto, result);
        verify(existente).setEvaluacion(nuevaEval);
        verify(repository).save(existente);
    }

    @Test
    void actualizar_deberiaLanzarExcepcionSiNoExiste() {
        OKRDTO req = mock(OKRDTO.class);
        when(repository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(OkrException.class, () -> service.actualizar(1L, req));
    }

    @Test
    void eliminar_deberiaEliminarOKR() {
        OKR entity = mock(OKR.class);
        when(repository.findById(1L)).thenReturn(Optional.of(entity));
        doNothing().when(repository).deleteById(1L);
        service.eliminar(1L);
        verify(repository).deleteById(1L);
    }

    @Test
    void eliminar_deberiaLanzarExcepcionSiNoExiste() {
        when(repository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(OkrException.class, () -> service.eliminar(1L));
    }

    @Test
    void cumplimientoPromedioPorEvaluacion_deberiaRetornarDTO() {
        OKRCumplimientoDTO dto = mock(OKRCumplimientoDTO.class);
        when(repository.cumplimientoPromedioPorEvaluacion(1L)).thenReturn(dto);
        assertEquals(dto, service.cumplimientoPromedioPorEvaluacion(1L));
    }

    @Test
    void rankingPorPeriodo_deberiaRetornarPagina() {
        OKRRankingDTO dto = mock(OKRRankingDTO.class);
        Pageable pageable = PageRequest.of(0, 10);
        Page<OKRRankingDTO> page = new PageImpl<>(List.of(dto));
        when(repository.rankingPorPeriodo("2024-01", pageable)).thenReturn(page);
        Page<OKRRankingDTO> result = service.rankingPorPeriodo("2024-01", pageable);
        assertEquals(1, result.getTotalElements());
        assertEquals(dto, result.getContent().getFirst());
    }

    @Test
    void findAll_deberiaRetornarPagina() {
        OKR entity = mock(OKR.class);
        OKRDTO dto = mock(OKRDTO.class);
        Pageable pageable = PageRequest.of(0, 10);
        Page<OKR> page = new PageImpl<>(List.of(entity));
        when(repository.findAll(pageable)).thenReturn(page);
        when(mapper.toDTO(entity)).thenReturn(dto);
        Page<OKRDTO> result = service.findAll(pageable);
        assertEquals(1, result.getTotalElements());
        assertEquals(dto, result.getContent().getFirst());
    }

    @Test
    void resumenDashboard_deberiaRetornarPagina() {
        OKRDashboardResumenDTO dto = mock(OKRDashboardResumenDTO.class);
        Pageable pageable = PageRequest.of(0, 10);
        Page<OKRDashboardResumenDTO> page = new PageImpl<>(List.of(dto));
        when(repository.resumenDashboardEntrePeriodos("2024-01", "2024-02", pageable)).thenReturn(page);
        Page<OKRDashboardResumenDTO> result = service.resumenDashboard("2024-01", "2024-02", pageable);
        assertEquals(1, result.getTotalElements());
        assertEquals(dto, result.getContent().getFirst());
    }

    @Test
    void resumenDashboard_deberiaLanzarExcepcionSiPeriodosInvalidos() {
        Pageable pageable = PageRequest.of(0, 10);
        assertThrows(IllegalArgumentException.class, () -> service.resumenDashboard("", "2024-02", pageable));
        assertThrows(IllegalArgumentException.class, () -> service.resumenDashboard("2024-01", "", pageable));
    }
}
