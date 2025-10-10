package org.example.apprrhh.contrato.adapters.in;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.apprrhh.contrato.application.ContratoService;
import org.example.apprrhh.contrato.application.dto.ContratoDTO;
import org.example.apprrhh.contrato.application.dto.ContratoRequest;
import org.example.apprrhh.contrato.domain.EstadoContrato;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ContratoController.class)
@WithMockUser(authorities = {"ROLE_USER"})
class ContratoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ContratoService service;

    @MockBean
    private org.example.apprrhh.LogSistema.application.LogSistemaService logSistemaService;

    @MockBean
    private org.example.apprrhh.notificacion.infrastructure.AlertingService alertingService;
    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void testCrear() throws Exception {
        ContratoRequest request = new ContratoRequest(1L, 1L, LocalDate.now(), LocalDate.now().plusYears(1), BigDecimal.valueOf(5000), null);
        ContratoDTO response = new ContratoDTO(1L, 1L, 1L, LocalDate.now(), LocalDate.now().plusYears(1), BigDecimal.valueOf(5000), EstadoContrato.VIGENTE, null);

        when(service.create(any(ContratoRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/contrato")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idContrato").value(1L))
                .andExpect(jsonPath("$.idEmpleado").value(1L))
                .andExpect(jsonPath("$.salario").value(5000));
    }

    @Test
    void testObtener() throws Exception {
        ContratoDTO response = new ContratoDTO(1L, 1L, 1L, LocalDate.now(), LocalDate.now().plusYears(1), BigDecimal.valueOf(5000), EstadoContrato.VIGENTE, null);

        when(service.get(1L)).thenReturn(response);

        mockMvc.perform(get("/api/contrato/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idContrato").value(1L))
                .andExpect(jsonPath("$.idEmpleado").value(1L));
    }

    @Test
    void testListar() throws Exception {
        List<ContratoDTO> contratos = Arrays.asList(
                new ContratoDTO(1L, 1L, 1L, LocalDate.now(), LocalDate.now().plusYears(1), BigDecimal.valueOf(5000), EstadoContrato.VIGENTE, null),
                new ContratoDTO(2L, 2L, 2L, LocalDate.now(), LocalDate.now().plusMonths(6), BigDecimal.valueOf(4000), EstadoContrato.VIGENTE, null)
        );
        Page<ContratoDTO> page = new PageImpl<>(contratos);

        when(service.list(any(PageRequest.class))).thenReturn(page);

        mockMvc.perform(get("/api/contrato")
                .param("page", "0")
                .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0].idContrato").value(1L))
                .andExpect(jsonPath("$.content[1].idEmpleado").value(2L));
    }

    @Test
    void testActualizar() throws Exception {
        ContratoRequest request = new ContratoRequest(1L, 1L, LocalDate.now(), LocalDate.now().plusYears(2), BigDecimal.valueOf(5500), null);
        ContratoDTO response = new ContratoDTO(1L, 1L, 1L, LocalDate.now(), LocalDate.now().plusYears(2), BigDecimal.valueOf(5500), EstadoContrato.VIGENTE, null);

        when(service.update(eq(1L), any(ContratoRequest.class))).thenReturn(response);

        mockMvc.perform(put("/api/contrato/1")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.salario").value(5500));
    }

    @Test
    void testEliminar() throws Exception {
        mockMvc.perform(delete("/api/contrato/1")
                .with(csrf()))
                .andExpect(status().isOk());
    }

    @Test
    void testFinalizar() throws Exception {
        ContratoDTO response = new ContratoDTO(1L, 1L, 1L, LocalDate.now(), LocalDate.now().plusYears(1), BigDecimal.valueOf(5000), EstadoContrato.FINALIZADO, null);

        when(service.finalizar(1L)).thenReturn(response);

        mockMvc.perform(post("/api/contrato/1/finalizar")
                .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("FINALIZADO"));
    }
}
