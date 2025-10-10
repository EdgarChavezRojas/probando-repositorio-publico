package org.example.apprrhh.TipoPago.adapters.in;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.apprrhh.TipoPago.application.TipoPagoService;
import org.example.apprrhh.TipoPago.application.dto.TipoPagoDTO;
import org.example.apprrhh.TipoPago.application.dto.TipoPagoRequest;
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

import java.util.Arrays;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(TipoPagoController.class)
@WithMockUser(username = "admin", roles = {"ADMIN"})
class TipoPagoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private TipoPagoService tipoPagoService;
    @MockBean
    private org.example.apprrhh.LogSistema.application.LogSistemaService logSistemaService;
    @MockBean
    private org.example.apprrhh.notificacion.infrastructure.AlertingService alertingService;
    @Autowired
    private ObjectMapper objectMapper;

    private TipoPagoDTO tipoPagoDTO;
    private TipoPagoRequest tipoPagoRequest;
    private Page<TipoPagoDTO> tipoPagoPage;

    @BeforeEach
    void setUp() {
        tipoPagoDTO = new TipoPagoDTO(
                1L, "Transferencia Bancaria", "Pago mediante transferencia bancaria"
        );

        tipoPagoRequest = new TipoPagoRequest(
                "Transferencia Bancaria", "Pago mediante transferencia bancaria"
        );

        tipoPagoPage = new PageImpl<>(Arrays.asList(tipoPagoDTO));
    }

    @Test
    void testGetAll() throws Exception {
        when(tipoPagoService.findAll(any(Pageable.class))).thenReturn(tipoPagoPage);

        mockMvc.perform(get("/api/tipo-pago")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.content[0].idTipoPago").value(1))
                .andExpect(jsonPath("$.content[0].nombre").value("Transferencia Bancaria"));

        verify(tipoPagoService).findAll(any(Pageable.class));
    }

    @Test
    void testGetById() throws Exception {
        when(tipoPagoService.findById(1L)).thenReturn(Optional.of(tipoPagoDTO));

        mockMvc.perform(get("/api/tipo-pago/1"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.idTipoPago").value(1))
                .andExpect(jsonPath("$.nombre").value("Transferencia Bancaria"));

        verify(tipoPagoService).findById(1L);
    }

    @Test
    void testGetByIdNotFound() throws Exception {
        when(tipoPagoService.findById(1L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/tipo-pago/1"))
                .andExpect(status().isNotFound());

        verify(tipoPagoService).findById(1L);
    }

    @Test
    void testCreate() throws Exception {
        when(tipoPagoService.create(any(TipoPagoRequest.class))).thenReturn(tipoPagoDTO);

        mockMvc.perform(post("/api/tipo-pago")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(tipoPagoRequest)))
                .andExpect(status().isCreated())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.idTipoPago").value(1))
                .andExpect(jsonPath("$.nombre").value("Transferencia Bancaria"));

        verify(tipoPagoService).create(any(TipoPagoRequest.class));
    }

    @Test
    void testUpdate() throws Exception {
        when(tipoPagoService.update(eq(1L), any(TipoPagoRequest.class))).thenReturn(Optional.of(tipoPagoDTO));

        mockMvc.perform(put("/api/tipo-pago/1")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(tipoPagoRequest)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.idTipoPago").value(1));

        verify(tipoPagoService).update(eq(1L), any(TipoPagoRequest.class));
    }

    @Test
    void testUpdateNotFound() throws Exception {
        when(tipoPagoService.update(eq(1L), any(TipoPagoRequest.class))).thenReturn(Optional.empty());

        mockMvc.perform(put("/api/tipo-pago/1")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(tipoPagoRequest)))
                .andExpect(status().isNotFound());

        verify(tipoPagoService).update(eq(1L), any(TipoPagoRequest.class));
    }

    @Test
    void testDelete() throws Exception {
        doNothing().when(tipoPagoService).deleteById(1L);

        mockMvc.perform(delete("/api/tipo-pago/1")
                        .with(csrf()))
                .andExpect(status().isNoContent());

        verify(tipoPagoService).deleteById(1L);
    }
}
