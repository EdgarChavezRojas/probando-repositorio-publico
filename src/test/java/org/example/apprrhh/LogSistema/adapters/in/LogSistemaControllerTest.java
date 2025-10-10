package org.example.apprrhh.LogSistema.adapters.in;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.apprrhh.LogSistema.application.LogSistemaService;
import org.example.apprrhh.LogSistema.application.dto.LogSistemaDTO;
import org.example.apprrhh.LogSistema.application.dto.LogSistemaRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(LogSistemaController.class)
class LogSistemaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private LogSistemaService service;

    @MockBean
    private org.example.apprrhh.notificacion.infrastructure.AlertingService alertingService;
    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @WithMockUser(roles = "ADMIN")
    void testCrear() throws Exception {
        // Given
        LogSistemaRequest request = LogSistemaRequest.builder()
                .fecha(LocalDateTime.of(2024, 1, 1, 10, 0))
                .nivel("ERROR")
                .modulo("LIQUIDACION")
                .mensaje("Error en liquidación")
                .stacktrace("java.lang.Exception: Test error")
                .usuarioAfectedado("usuario1")
                .endpoint("/api/liquidaciones")
                .requestId("req-123")
                .build();

        LogSistemaDTO response = LogSistemaDTO.builder()
                .id(1L)
                .fecha(LocalDateTime.of(2024, 1, 1, 10, 0))
                .nivel("ERROR")
                .modulo("LIQUIDACION")
                .mensaje("Error en liquidación")
                .stacktrace("java.lang.Exception: Test error")
                .usuarioAfectedado("usuario1")
                .endpoint("/api/liquidaciones")
                .requestId("req-123")
                .build();

        when(service.crear(any(LogSistemaRequest.class))).thenReturn(response);

        // When & Then
        mockMvc.perform(post("/api/log-sistema")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.nivel").value("ERROR"))
                .andExpect(jsonPath("$.modulo").value("LIQUIDACION"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void testObtener() throws Exception {
        // Given
        LogSistemaDTO response = LogSistemaDTO.builder()
                .id(1L)
                .fecha(LocalDateTime.of(2024, 1, 1, 10, 0))
                .nivel("ERROR")
                .modulo("LIQUIDACION")
                .mensaje("Error en liquidación")
                .build();

        when(service.obtener(1L)).thenReturn(response);

        // When & Then
        mockMvc.perform(get("/api/log-sistema/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.nivel").value("ERROR"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void testEliminar() throws Exception {
        // Given
        doNothing().when(service).eliminar(1L);

        // When & Then
        mockMvc.perform(delete("/api/log-sistema/1")
                        .with(csrf()))
                .andExpect(status().isNoContent());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void testBuscar() throws Exception {
        // Given
        LogSistemaDTO dto = LogSistemaDTO.builder()
                .id(1L)
                .fecha(LocalDateTime.of(2024, 1, 1, 10, 0))
                .nivel("ERROR")
                .modulo("LIQUIDACION")
                .mensaje("Error en liquidación")
                .build();

        Page<LogSistemaDTO> page = new PageImpl<>(List.of(dto), PageRequest.of(0, 10), 1);
        when(service.buscar(any(), any(), any(), any(), any(Pageable.class))).thenReturn(page);

        // When & Then
        mockMvc.perform(get("/api/log-sistema")
                        .param("modulo", "LIQUIDACION")
                        .param("nivel", "ERROR")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(1L))
                .andExpect(jsonPath("$.content[0].nivel").value("ERROR"));
    }
}
