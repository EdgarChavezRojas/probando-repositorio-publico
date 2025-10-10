package org.example.apprrhh.jornadaDiaria.adapters.in;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.apprrhh.jornadaDiaria.application.JornadaDiariaService;
import org.example.apprrhh.jornadaDiaria.application.dto.JornadaDiariaDTO;
import org.example.apprrhh.jornadaDiaria.application.dto.JornadaDiariaRequest;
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
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(JornadaDiariaController.class)
class JornadaDiariaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private JornadaDiariaService service;
    @MockBean
    private org.example.apprrhh.LogSistema.application.LogSistemaService logSistemaService;

    @MockBean
    private org.example.apprrhh.notificacion.infrastructure.AlertingService alertingService;
    @Autowired
    private ObjectMapper objectMapper;

    private JornadaDiariaDTO jornadaDTO;

    @BeforeEach
    void setUp() {
        JornadaDiariaRequest jornadaRequest = new JornadaDiariaRequest(
                1L,
                LocalDate.of(2024, 1, 15),
                480,
                15,
                60,
                "COMPLETO",
                "Jornada normal",
                1L,
                1L
        );

        jornadaDTO = new JornadaDiariaDTO(
                1L,
                1L,
                LocalDate.of(2024, 1, 15),
                480,
                15,
                60,
                "COMPLETO",
                "Jornada normal"
        );
    }

    @Test
    @WithMockUser(roles = "USER")
    void testDelete() throws Exception {
        doNothing().when(service).delete(1L);

        mockMvc.perform(delete("/jornadas/1")
                        .with(csrf()))
                .andExpect(status().isNoContent());

        verify(service).delete(1L);
    }

    @Test
    @WithMockUser(roles = "USER")
    void testFindById() throws Exception {
        when(service.findById(1L)).thenReturn(jornadaDTO);

        mockMvc.perform(get("/jornadas/1")
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.idJornada").value(1L))
                .andExpect(jsonPath("$.idEmpleado").value(1L))
                .andExpect(jsonPath("$.fecha").value("2024-01-15"))
                .andExpect(jsonPath("$.minTrabajados").value(480))
                .andExpect(jsonPath("$.estado").value("COMPLETO"));

        verify(service).findById(1L);
    }

    @Test
    @WithMockUser(roles = "USER")
    void testFindAll() throws Exception {
        Pageable pageable = PageRequest.of(0, 10);
        Page<JornadaDiariaDTO> page = new PageImpl<>(List.of(jornadaDTO), pageable, 1);

        when(service.findAll(any(Pageable.class))).thenReturn(page);

        mockMvc.perform(get("/jornadas")
                        .with(csrf())
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0].idJornada").value(1L))
                .andExpect(jsonPath("$.totalElements").value(1));

        verify(service).findAll(any(Pageable.class));
    }

    @Test
    @WithMockUser(roles = "USER")
    void testFindByEmpleadoAndRango() throws Exception {
        Pageable pageable = PageRequest.of(0, 10);
        Page<JornadaDiariaDTO> page = new PageImpl<>(List.of(jornadaDTO), pageable, 1);
        LocalDate desde = LocalDate.of(2024, 1, 1);
        LocalDate hasta = LocalDate.of(2024, 1, 31);

        when(service.findByEmpleadoAndRango(eq(1L), eq(desde), eq(hasta), any(Pageable.class)))
                .thenReturn(page);

        mockMvc.perform(get("/jornadas/empleado/1/rango")
                        .with(csrf())
                        .param("desde", "2024-01-01")
                        .param("hasta", "2024-01-31")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0].idEmpleado").value(1L))
                .andExpect(jsonPath("$.totalElements").value(1));

        verify(service).findByEmpleadoAndRango(eq(1L), eq(desde), eq(hasta), any(Pageable.class));
    }

    @Test
    @WithMockUser(roles = "USER")
    void testCalcularDesdeMarcaciones() throws Exception {
        LocalDate fecha = LocalDate.of(2024, 1, 15);

        when(service.calcularDesdeMarcaciones(1L, fecha, 1L, 1L)).thenReturn(jornadaDTO);

        mockMvc.perform(post("/jornadas/empleado/1/fecha/2024-01-15/1/1/calcular")
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.idJornada").value(1L))
                .andExpect(jsonPath("$.idEmpleado").value(1L))
                .andExpect(jsonPath("$.fecha").value("2024-01-15"));

        verify(service).calcularDesdeMarcaciones(1L, fecha, 1L, 1L);
    }

    @Test
    @WithMockUser(roles = "USER")
    void testAjustarJornada() throws Exception {
        when(service.ajustar(1L, 1L, 1L, "Ajuste manual")).thenReturn(jornadaDTO);

        mockMvc.perform(put("/jornadas/1/ajustar")
                        .with(csrf())
                        .param("idReglaAsistencia", "1")
                        .param("idReglaHoraExtra", "1")
                        .param("observacion", "Ajuste manual"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.idJornada").value(1L))
                .andExpect(jsonPath("$.observacion").value("Jornada normal"));

        verify(service).ajustar(1L, 1L, 1L, "Ajuste manual");
    }
}
