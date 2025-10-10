package org.example.apprrhh.tipoIngreso.adapters.in;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.apprrhh.tipoIngreso.application.TipoIngresoService;
import org.example.apprrhh.tipoIngreso.application.dto.TipoIngresoDTO;
import org.example.apprrhh.tipoIngreso.application.dto.TipoIngresoRequest;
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
import java.util.Arrays;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(TipoIngresoController.class)
@WithMockUser(username = "admin", roles = {"ADMIN"})
class TipoIngresoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private TipoIngresoService service;
    @MockBean
    private org.example.apprrhh.LogSistema.application.LogSistemaService logSistemaService;
    @MockBean
    private org.example.apprrhh.notificacion.infrastructure.AlertingService alertingService;
    @Autowired
    private ObjectMapper objectMapper;

    private TipoIngresoDTO tipoIngresoDTO;
    private TipoIngresoRequest tipoIngresoRequest;
    private Page<TipoIngresoDTO> tipoIngresoPage;

    @BeforeEach
    void setUp() {
        tipoIngresoDTO = new TipoIngresoDTO(
                1L, "Sueldo Base", "Sueldo base mensual del empleado", false, BigDecimal.valueOf(1.0)
        );

        tipoIngresoRequest = new TipoIngresoRequest(
                "Sueldo Base", "Sueldo base mensual del empleado", false, BigDecimal.valueOf(1.0)
        );

        tipoIngresoPage = new PageImpl<>(Arrays.asList(tipoIngresoDTO));
    }

    @Test
    void testCreate() throws Exception {
        when(service.create(any(TipoIngresoRequest.class))).thenReturn(tipoIngresoDTO);

        mockMvc.perform(post("/api/tipo-ingreso")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(tipoIngresoRequest)))
                .andExpect(status().isCreated())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.idTipoIng").value(1))
                .andExpect(jsonPath("$.nombre").value("Sueldo Base"))
                .andExpect(jsonPath("$.descripcion").value("Sueldo base mensual del empleado"))
                .andExpect(jsonPath("$.esHoraExtra").value(false))
                .andExpect(jsonPath("$.factor").value(1.0));

        verify(service).create(any(TipoIngresoRequest.class));
    }

    @Test
    void testFindById() throws Exception {
        when(service.findById(1L)).thenReturn(tipoIngresoDTO);

        mockMvc.perform(get("/api/tipo-ingreso/1"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.idTipoIng").value(1))
                .andExpect(jsonPath("$.nombre").value("Sueldo Base"))
                .andExpect(jsonPath("$.esHoraExtra").value(false));

        verify(service).findById(1L);
    }

    @Test
    void testFindAll() throws Exception {
        when(service.findAll(any(Pageable.class))).thenReturn(tipoIngresoPage);

        mockMvc.perform(get("/api/tipo-ingreso")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.content[0].idTipoIng").value(1))
                .andExpect(jsonPath("$.content[0].nombre").value("Sueldo Base"));

        verify(service).findAll(any(Pageable.class));
    }

    @Test
    void testUpdate() throws Exception {
        when(service.update(eq(1L), any(TipoIngresoRequest.class))).thenReturn(tipoIngresoDTO);

        mockMvc.perform(put("/api/tipo-ingreso/1")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(tipoIngresoRequest)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.idTipoIng").value(1));

        verify(service).update(eq(1L), any(TipoIngresoRequest.class));
    }

    @Test
    void testDelete() throws Exception {
        doNothing().when(service).delete(1L);

        mockMvc.perform(delete("/api/tipo-ingreso/1")
                        .with(csrf()))
                .andExpect(status().isNoContent());

        verify(service).delete(1L);
    }
}
