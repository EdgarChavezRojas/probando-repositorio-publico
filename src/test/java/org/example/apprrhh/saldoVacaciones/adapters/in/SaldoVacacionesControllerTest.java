package org.example.apprrhh.saldoVacaciones.adapters.in;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.apprrhh.saldoVacaciones.application.SaldoVacacionesService;
import org.example.apprrhh.saldoVacaciones.application.dto.SaldoVacacionesDTO;
import org.example.apprrhh.saldoVacaciones.application.dto.SaldoVacacionesRequest;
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
import java.util.Collections;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(SaldoVacacionesController.class)
@WithMockUser(username = "admin", roles = {"ADMIN"})
class SaldoVacacionesControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private SaldoVacacionesService service;
    @MockBean
    private org.example.apprrhh.LogSistema.application.LogSistemaService logSistemaService;
    @MockBean
    private org.example.apprrhh.notificacion.infrastructure.AlertingService alertingService;
    @Autowired
    private ObjectMapper objectMapper;

    private SaldoVacacionesDTO saldoDTO;
    private SaldoVacacionesRequest saldoRequest;
    private Page<SaldoVacacionesDTO> saldoPage;

    @BeforeEach
    void setUp() {
        saldoDTO = new SaldoVacacionesDTO(
                1L, 1L, 1L, 2024, 20, 5, 15
        );

        saldoRequest = new SaldoVacacionesRequest(
                1L, 1L, 2024, 20, 5
        );

        saldoPage = new PageImpl<>(Collections.singletonList(saldoDTO));
    }

    @Test
    void testCrear() throws Exception {
        when(service.crear(any(SaldoVacacionesRequest.class))).thenReturn(saldoDTO);

        mockMvc.perform(post("/api/saldo-vacaciones")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(saldoRequest)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.idSaldoVacaciones").value(1))
                .andExpect(jsonPath("$.idEmpleado").value(1))
                .andExpect(jsonPath("$.anio").value(2024))
                .andExpect(jsonPath("$.diasAsignados").value(20))
                .andExpect(jsonPath("$.diasSaldo").value(15));

        verify(service).crear(any(SaldoVacacionesRequest.class));
    }

    @Test
    void testActualizar() throws Exception {
        when(service.actualizar(eq(1L), any(SaldoVacacionesRequest.class))).thenReturn(saldoDTO);

        mockMvc.perform(put("/api/saldo-vacaciones/1")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(saldoRequest)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.idSaldoVacaciones").value(1));

        verify(service).actualizar(eq(1L), any(SaldoVacacionesRequest.class));
    }

    @Test
    void testEliminar() throws Exception {
        doNothing().when(service).eliminar(1L);

        mockMvc.perform(delete("/api/saldo-vacaciones/1")
                        .with(csrf()))
                .andExpect(status().isNoContent());

        verify(service).eliminar(1L);
    }

    @Test
    void testObtenerPorId() throws Exception {
        when(service.obtenerPorId(1L)).thenReturn(saldoDTO);

        mockMvc.perform(get("/api/saldo-vacaciones/1"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.idSaldoVacaciones").value(1))
                .andExpect(jsonPath("$.idEmpleado").value(1))
                .andExpect(jsonPath("$.anio").value(2024));

        verify(service).obtenerPorId(1L);
    }

    @Test
    void testListar() throws Exception {
        when(service.listar(any(Pageable.class))).thenReturn(saldoPage);

        mockMvc.perform(get("/api/saldo-vacaciones")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.content[0].idSaldoVacaciones").value(1))
                .andExpect(jsonPath("$.content[0].idEmpleado").value(1));

        verify(service).listar(any(Pageable.class));
    }

    @Test
    void testListarPorEmpleado() throws Exception {
        when(service.listarPorEmpleado(eq(1L), any(Pageable.class))).thenReturn(saldoPage);

        mockMvc.perform(get("/api/saldo-vacaciones/empleado/1")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.content[0].idSaldoVacaciones").value(1))
                .andExpect(jsonPath("$.content[0].idEmpleado").value(1));

        verify(service).listarPorEmpleado(eq(1L), any(Pageable.class));
    }

    @Test
    void testBuscarPorEmpleadoYAnio() throws Exception {
        when(service.buscarPorEmpleadoYAnio(1L, 2024)).thenReturn(saldoDTO);

        mockMvc.perform(get("/api/saldo-vacaciones/empleado/1/anio/2024"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.idSaldoVacaciones").value(1))
                .andExpect(jsonPath("$.idEmpleado").value(1))
                .andExpect(jsonPath("$.anio").value(2024));

        verify(service).buscarPorEmpleadoYAnio(1L, 2024);
    }
}
