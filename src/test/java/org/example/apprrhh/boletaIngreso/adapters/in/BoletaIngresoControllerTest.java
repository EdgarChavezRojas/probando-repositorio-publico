package org.example.apprrhh.boletaIngreso.adapters.in;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.apprrhh.boletaIngreso.application.BoletaIngresoService;
import org.example.apprrhh.boletaIngreso.application.dto.BoletaIngresoDTO;
import org.example.apprrhh.boletaIngreso.application.dto.BoletaIngresoRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.Collections;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(BoletaIngresoController.class)
@WithMockUser(roles = "USER")
class BoletaIngresoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private BoletaIngresoService service;
    @MockBean
    private org.example.apprrhh.LogSistema.application.LogSistemaService logSistemaService;

    @MockBean
    private org.example.apprrhh.notificacion.infrastructure.AlertingService alertingService;
    @Autowired
    private ObjectMapper objectMapper;

    private BoletaIngresoDTO boletaIngresoDTO;
    private BoletaIngresoRequest boletaIngresoRequest;

    @BeforeEach
    void setUp() {
        boletaIngresoDTO = new BoletaIngresoDTO(
                1L,
                1L,
                BigDecimal.valueOf(2000)
        );

        boletaIngresoRequest = new BoletaIngresoRequest(
                1L,
                1L,
                BigDecimal.valueOf(2000)
        );
    }

    @Test
    void crear_DeberiaCrearBoletaIngreso() throws Exception {
        when(service.create(any(BoletaIngresoRequest.class))).thenReturn(boletaIngresoDTO);

        mockMvc.perform(post("/api/boleta-ingreso")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(boletaIngresoRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idBoleta").value(1L))
                .andExpect(jsonPath("$.idIngreso").value(1L))
                .andExpect(jsonPath("$.monto").value(2000));

        verify(service).create(any(BoletaIngresoRequest.class));
    }

    @Test
    void obtenerPorBoleta_DeberiaRetornarBoletasIngresoPorBoleta() throws Exception {
        Page<BoletaIngresoDTO> page = new PageImpl<>(Collections.singletonList(boletaIngresoDTO));
        when(service.getByBoleta(eq(1L), any(Pageable.class))).thenReturn(page);

        mockMvc.perform(get("/api/boleta-ingreso/boleta/1")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].idBoleta").value(1L));

        verify(service).getByBoleta(eq(1L), any(Pageable.class));
    }

    @Test
    void obtenerPorIngreso_DeberiaRetornarBoletasIngresoPorIngreso() throws Exception {
        Page<BoletaIngresoDTO> page = new PageImpl<>(Collections.singletonList(boletaIngresoDTO));
        when(service.getByIngreso(eq(1L), any(Pageable.class))).thenReturn(page);

        mockMvc.perform(get("/api/boleta-ingreso/ingreso/1")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].idIngreso").value(1L));

        verify(service).getByIngreso(eq(1L), any(Pageable.class));
    }

    @Test
    void listar_DeberiaRetornarTodasLasBoletasIngresos() throws Exception {
        Page<BoletaIngresoDTO> page = new PageImpl<>(Collections.singletonList(boletaIngresoDTO));
        when(service.getAll(any(Pageable.class))).thenReturn(page);

        mockMvc.perform(get("/api/boleta-ingreso")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].idBoleta").value(1L));

        verify(service).getAll(any(Pageable.class));
    }

    @Test
    void obtenerPorId_DeberiaRetornarBoletaIngresoPorId() throws Exception {
        when(service.getById(any())).thenReturn(boletaIngresoDTO);
        mockMvc.perform(get("/api/boleta-ingreso/1/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idBoleta").value(1L))
                .andExpect(jsonPath("$.idIngreso").value(1L))
                .andExpect(jsonPath("$.monto").value(2000));
        verify(service).getById(any());
    }


    @Test
    void eliminar_DeberiaEliminarBoletaIngreso() throws Exception {
        doNothing().when(service).delete(any());
        mockMvc.perform(delete("/api/boleta-ingreso/1/1")
                        .with(csrf()))
                .andExpect(status().isNoContent());
        verify(service).delete(any());
    }

    @Test
    void consolidadoPorBoleta_DeberiaRetornarConsolidado() throws Exception {
        when(service.obtenerConsolidadoPorBoleta(eq(1L))).thenReturn(BigDecimal.valueOf(2000));
        mockMvc.perform(get("/api/boleta-ingreso/consolidado/boleta/1"))
                .andExpect(status().isOk())
                .andExpect(content().string("2000"));
        verify(service).obtenerConsolidadoPorBoleta(eq(1L));
    }

    @Test
    void consolidadoPorIngreso_DeberiaRetornarConsolidado() throws Exception {
        when(service.obtenerConsolidadoPorIngreso(eq(1L))).thenReturn(BigDecimal.valueOf(2000));
        mockMvc.perform(get("/api/boleta-ingreso/consolidado/ingreso/1"))
                .andExpect(status().isOk())
                .andExpect(content().string("2000"));
        verify(service).obtenerConsolidadoPorIngreso(eq(1L));
    }

    @Test
    void buscarPorMonto_DeberiaRetornarBoletasPorMonto() throws Exception {
        Page<BoletaIngresoDTO> page = new PageImpl<>(Collections.singletonList(boletaIngresoDTO));
        when(service.buscarPorMonto(eq(BigDecimal.valueOf(1000)), eq(BigDecimal.valueOf(3000)), any(Pageable.class))).thenReturn(page);
        mockMvc.perform(get("/api/boleta-ingreso/filtro/monto")
                        .param("min", "1000")
                        .param("max", "3000")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].idBoleta").value(1L));
        verify(service).buscarPorMonto(eq(BigDecimal.valueOf(1000)), eq(BigDecimal.valueOf(3000)), any(Pageable.class));
    }

    @Test
    void buscarPorPeriodo_DeberiaRetornarBoletasPorPeriodo() throws Exception {
        Page<BoletaIngresoDTO> page = new PageImpl<>(Collections.singletonList(boletaIngresoDTO));
        when(service.buscarPorPeriodo(any(), any(), any(Pageable.class))).thenReturn(page);
        mockMvc.perform(get("/api/boleta-ingreso/filtro/periodo")
                        .param("desde", "2025-10-01")
                        .param("hasta", "2025-10-08")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].idBoleta").value(1L));
        verify(service).buscarPorPeriodo(any(), any(), any(Pageable.class));
    }

    @Test
    void buscarPorSucursal_DeberiaRetornarBoletasPorSucursal() throws Exception {
        Page<BoletaIngresoDTO> page = new PageImpl<>(Collections.singletonList(boletaIngresoDTO));
        when(service.buscarPorSucursal(eq(1L), any(Pageable.class))).thenReturn(page);
        mockMvc.perform(get("/api/boleta-ingreso/filtro/sucursal/1")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].idBoleta").value(1L));
        verify(service).buscarPorSucursal(eq(1L), any(Pageable.class));
    }

    @Test
    void exportPdf_DeberiaExportarBoletaIngresoPDF() throws Exception {
        byte[] pdfBytes = new byte[]{1,2,3,4};
        when(service.exportarBoletaIngresosPdf(eq(1L))).thenReturn(pdfBytes);
        mockMvc.perform(get("/api/boleta-ingreso/1/pdf"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Disposition", "attachment; filename=boleta_ingresos.pdf"))
                .andExpect(content().contentType(MediaType.APPLICATION_PDF))
                .andExpect(content().bytes(pdfBytes));
        verify(service).exportarBoletaIngresosPdf(eq(1L));
    }

}
