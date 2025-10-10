package org.example.apprrhh.horarioEmpleado.adapters.in;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.apprrhh.horarioEmpleado.application.HorarioEmpleadoService;
import org.example.apprrhh.horarioEmpleado.application.dto.HorarioEmpleadoDTO;
import org.example.apprrhh.horarioEmpleado.application.dto.HorarioEmpleadoRequest;
import org.junit.jupiter.api.BeforeEach;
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

import java.time.LocalTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(HorarioEmpleadoController.class)
class HorarioEmpleadoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private HorarioEmpleadoService service;
    @MockBean
    private org.example.apprrhh.LogSistema.application.LogSistemaService logSistemaService;

    @MockBean
    private org.example.apprrhh.notificacion.infrastructure.AlertingService alertingService;
    @Autowired
    private ObjectMapper objectMapper;

    private HorarioEmpleadoRequest horarioRequest;
    private HorarioEmpleadoDTO horarioDTO;

    @BeforeEach
    void setUp() {
        horarioRequest = new HorarioEmpleadoRequest(
                1L,
                1L,
                1L,
                1,
                LocalTime.of(8, 0),
                LocalTime.of(17, 0),
                15,
                true
        );

        horarioDTO = new HorarioEmpleadoDTO(
                1L,
                1L,
                1L,
                1L,
                1,
                LocalTime.of(8, 0),
                LocalTime.of(17, 0),
                15,
                true
        );
    }

    @Test
    @WithMockUser(roles = "USER")
    void testCrear() throws Exception {
        when(service.crear(any(HorarioEmpleadoRequest.class))).thenReturn(horarioDTO);

        mockMvc.perform(post("/api/horarios")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(horarioRequest)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.idHorarioEmpleado").value(1L))
                .andExpect(jsonPath("$.idEmpleado").value(1L))
                .andExpect(jsonPath("$.diaSemana").value(1))
                .andExpect(jsonPath("$.horaInicio").value("08:00:00"))
                .andExpect(jsonPath("$.horaFin").value("17:00:00"))
                .andExpect(jsonPath("$.toleranciaMinOverride").value(15))
                .andExpect(jsonPath("$.obligatorio").value(true));

        verify(service).crear(any(HorarioEmpleadoRequest.class));
    }

    @Test
    @WithMockUser(roles = "USER")
    void testObtener() throws Exception {
        when(service.obtener(1L)).thenReturn(horarioDTO);

        mockMvc.perform(get("/api/horarios/1")
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.idHorarioEmpleado").value(1L))
                .andExpect(jsonPath("$.idEmpleado").value(1L))
                .andExpect(jsonPath("$.diaSemana").value(1))
                .andExpect(jsonPath("$.obligatorio").value(true));

        verify(service).obtener(1L);
    }

    @Test
    @WithMockUser(roles = "USER")
    void testListar() throws Exception {
        Pageable pageable = PageRequest.of(0, 10);
        Page<HorarioEmpleadoDTO> page = new PageImpl<>(List.of(horarioDTO), pageable, 1);

        when(service.listar(any(Pageable.class))).thenReturn(page);

        mockMvc.perform(get("/api/horarios")
                        .with(csrf())
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0].idHorarioEmpleado").value(1L))
                .andExpect(jsonPath("$.content[0].idEmpleado").value(1L))
                .andExpect(jsonPath("$.totalElements").value(1));

        verify(service).listar(any(Pageable.class));
    }

    @Test
    @WithMockUser(roles = "USER")
    void testUpdate() throws Exception {
        when(service.update(eq(1L), any(HorarioEmpleadoRequest.class))).thenReturn(horarioDTO);

        mockMvc.perform(put("/api/horarios/1")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(horarioRequest)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.idHorarioEmpleado").value(1L))
                .andExpect(jsonPath("$.diaSemana").value(1))
                .andExpect(jsonPath("$.obligatorio").value(true));

        verify(service).update(eq(1L), any(HorarioEmpleadoRequest.class));
    }

    @Test
    @WithMockUser(roles = "USER")
    void testEliminar() throws Exception {
        doNothing().when(service).eliminar(1L);

        mockMvc.perform(delete("/api/horarios/1")
                        .with(csrf()))
                .andExpect(status().isNoContent());

        verify(service).eliminar(1L);
    }
}
