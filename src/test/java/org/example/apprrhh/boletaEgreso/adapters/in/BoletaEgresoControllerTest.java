package org.example.apprrhh.boletaEgreso.adapters.in;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.apprrhh.boletaEgreso.application.BoletaEgresoService;
import org.example.apprrhh.boletaEgreso.application.dto.BoletaEgresoDTO;
import org.example.apprrhh.boletaEgreso.application.dto.BoletaEgresoRequest;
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

@WebMvcTest(BoletaEgresoController.class)
@WithMockUser(roles = "USER")
class BoletaEgresoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private BoletaEgresoService service;
    @MockBean
    private org.example.apprrhh.LogSistema.application.LogSistemaService logSistemaService;

    @MockBean
    private org.example.apprrhh.notificacion.infrastructure.AlertingService alertingService;
    @Autowired
    private ObjectMapper objectMapper;

    private BoletaEgresoDTO boletaEgresoDTO;
    private BoletaEgresoRequest boletaEgresoRequest;

    @BeforeEach
    void setUp() {
        boletaEgresoDTO = new BoletaEgresoDTO(
                1L,
                1L,
                "DOC-001",
                BigDecimal.valueOf(1500)
        );

        boletaEgresoRequest = new BoletaEgresoRequest(
                1L,
                1L,
                BigDecimal.valueOf(1500)
        );
    }

    @Test
    void crear_DeberiaCrearBoletaEgreso() throws Exception {
        when(service.crear(any(BoletaEgresoRequest.class))).thenReturn(boletaEgresoDTO);

        mockMvc.perform(post("/api/boleta-egreso")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(boletaEgresoRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idBoleta").value(1L))
                .andExpect(jsonPath("$.idEgreso").value(1L))
                .andExpect(jsonPath("$.monto").value(1500));

        verify(service).crear(any(BoletaEgresoRequest.class));
    }

    @Test
    void obtenerPorBoleta_DeberiaRetornarBoletasEgresoPorBoleta() throws Exception {
        Page<BoletaEgresoDTO> page = new PageImpl<>(Collections.singletonList(boletaEgresoDTO));
        when(service.obtenerPorBoleta(eq(1L), any(Pageable.class))).thenReturn(page);

        mockMvc.perform(get("/api/boleta-egreso/boleta/1")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].idBoleta").value(1L));

        verify(service).obtenerPorBoleta(eq(1L), any(Pageable.class));
    }

    @Test
    void obtenerPorEgreso_DeberiaRetornarBoletasEgresoPorEgreso() throws Exception {
        Page<BoletaEgresoDTO> page = new PageImpl<>(Collections.singletonList(boletaEgresoDTO));
        when(service.obtenerPorEgreso(eq(1L), any(Pageable.class))).thenReturn(page);

        mockMvc.perform(get("/api/boleta-egreso/egreso/1")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].idEgreso").value(1L));

        verify(service).obtenerPorEgreso(eq(1L), any(Pageable.class));
    }

    @Test
    void generarReporte_DeberiaRetornarPDF() throws Exception {
        byte[] pdfBytes = new byte[]{1, 2, 3, 4};
        when(service.generarReportePorBoleta(1L)).thenReturn(pdfBytes);

        mockMvc.perform(get("/api/boleta-egreso/boleta/1/reporte"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Disposition", "attachment; filename=reporte_egresos.pdf"))
                .andExpect(content().contentType(MediaType.APPLICATION_PDF))
                .andExpect(content().bytes(pdfBytes));

        verify(service).generarReportePorBoleta(1L);
    }
}
