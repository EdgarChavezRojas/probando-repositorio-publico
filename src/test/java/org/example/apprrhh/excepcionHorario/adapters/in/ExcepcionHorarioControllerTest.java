package org.example.apprrhh.excepcionHorario.adapters.in;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.apprrhh.excepcionHorario.application.ExcepcionHorarioService;
import org.example.apprrhh.excepcionHorario.application.dto.ExcepcionHorarioDTO;
import org.example.apprrhh.excepcionHorario.application.dto.ExcepcionHorarioRequest;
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

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ExcepcionHorarioController.class)
class ExcepcionHorarioControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ExcepcionHorarioService service;
    @MockBean
    private org.example.apprrhh.LogSistema.application.LogSistemaService logSistemaService;

    @MockBean
    private org.example.apprrhh.notificacion.infrastructure.AlertingService alertingService;
    @Autowired
    private ObjectMapper objectMapper;

    private ExcepcionHorarioRequest excepcionRequest;
    private ExcepcionHorarioDTO excepcionDTO;

    @BeforeEach
    void setUp() {
        LocalDate fechaActual = LocalDate.now();
        excepcionRequest = new ExcepcionHorarioRequest(
                1L,
                fechaActual,
                LocalTime.of(9, 0),
                LocalTime.of(17, 0),
                "Horario especial por reunión con cliente"
        );

        excepcionDTO = new ExcepcionHorarioDTO(
                1L,
                1L,
                fechaActual,
                LocalTime.of(9, 0),
                LocalTime.of(17, 0),
                "Horario especial por reunión con cliente"
        );
    }

    @Test
    @WithMockUser(roles = "USER")
    void testCrear() throws Exception {
        when(service.crear(any(ExcepcionHorarioRequest.class))).thenReturn(excepcionDTO);

        mockMvc.perform(post("/api/excepciones-horario")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(excepcionRequest)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.idExcepcionHorario").value(1L))
                .andExpect(jsonPath("$.idEmpleado").value(1L))
                .andExpect(jsonPath("$.fecha").value(LocalDate.now().toString()))
                .andExpect(jsonPath("$.horaInicio").value("09:00:00"))
                .andExpect(jsonPath("$.horaFin").value("17:00:00"))
                .andExpect(jsonPath("$.motivo").value("Horario especial por reunión con cliente"));

        verify(service).crear(any(ExcepcionHorarioRequest.class));
    }

    @Test
    @WithMockUser(roles = "USER")
    void testObtener() throws Exception {
        when(service.obtener(1L)).thenReturn(excepcionDTO);

        mockMvc.perform(get("/api/excepciones-horario/1")
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.idExcepcionHorario").value(1L))
                .andExpect(jsonPath("$.idEmpleado").value(1L))
                .andExpect(jsonPath("$.fecha").value("2026-01-13"))
                .andExpect(jsonPath("$.motivo").value("Horario especial por reunión con cliente"));
    // funciona con la fecha actual, hay que cambiarla diariamente
        verify(service).obtener(1L);
    }

    @Test
    @WithMockUser(roles = "USER")
    void testListar() throws Exception {
        Pageable pageable = PageRequest.of(0, 10);
        Page<ExcepcionHorarioDTO> page = new PageImpl<>(List.of(excepcionDTO), pageable, 1);

        when(service.listar(any(Pageable.class))).thenReturn(page);

        mockMvc.perform(get("/api/excepciones-horario")
                        .with(csrf())
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0].idExcepcionHorario").value(1L))
                .andExpect(jsonPath("$.content[0].idEmpleado").value(1L))
                .andExpect(jsonPath("$.totalElements").value(1));

        verify(service).listar(any(Pageable.class));
    }

    @Test
    @WithMockUser(roles = "USER")
    void testActualizar() throws Exception {
        when(service.update(eq(1L), any(ExcepcionHorarioRequest.class))).thenReturn(excepcionDTO);

        mockMvc.perform(put("/api/excepciones-horario/1")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(excepcionRequest)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.idExcepcionHorario").value(1L))
                .andExpect(jsonPath("$.motivo").value("Horario especial por reunión con cliente"));

        verify(service).update(eq(1L), any(ExcepcionHorarioRequest.class));
    }

    @Test
    @WithMockUser(roles = "USER")
    void testEliminar() throws Exception {
        doNothing().when(service).eliminar(1L);

        mockMvc.perform(delete("/api/excepciones-horario/1")
                        .with(csrf()))
                .andExpect(status().isNoContent());

        verify(service).eliminar(1L);
    }
}
