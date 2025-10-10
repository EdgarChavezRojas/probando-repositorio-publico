package org.example.apprrhh.marcacion.adapters.in;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.apprrhh.marcacion.application.MarcacionService;
import org.example.apprrhh.marcacion.application.dto.EvaluarAsistenciaMarcacionRequest;
import org.example.apprrhh.marcacion.application.dto.EvaluarAsistenciaMarcacionResponse;
import org.example.apprrhh.marcacion.application.dto.MarcacionDTO;
import org.example.apprrhh.marcacion.application.dto.MarcacionRequest;
import org.example.apprrhh.reglaAsistencia.domain.ResultadoAsistencia;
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
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(MarcacionController.class)
@WithMockUser(roles = "USER")
class MarcacionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private MarcacionService marcacionService;
    @MockBean
    private org.example.apprrhh.LogSistema.application.LogSistemaService logSistemaService;

    @MockBean
    private org.example.apprrhh.notificacion.infrastructure.AlertingService alertingService;
    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void createMarcacion_ShouldReturnCreatedMarcacion() throws Exception {
        // Given
        MarcacionRequest request = new MarcacionRequest(
                1L,
                LocalDate.of(2025, 1, 15),
                LocalTime.of(8, 0),
                "ENTRADA",
                "RELOJ"
        );

        MarcacionDTO response = new MarcacionDTO(
                1L,
                1L,
                LocalDate.of(2025, 1, 15),
                LocalTime.of(8, 0),
                "ENTRADA",
                "RELOJ"
        );

        when(marcacionService.create(any(MarcacionRequest.class))).thenReturn(response);

        // When & Then
        mockMvc.perform(post("/api/marcaciones")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idMarc").value(1L))
                .andExpect(jsonPath("$.idEmpleado").value(1L))
                .andExpect(jsonPath("$.fecha").value("2025-01-15"))
                .andExpect(jsonPath("$.hora").value("08:00:00"))
                .andExpect(jsonPath("$.tipo").value("ENTRADA"))
                .andExpect(jsonPath("$.origen").value("RELOJ"));
    }

    @Test
    void updateMarcacion_ShouldReturnUpdatedMarcacion() throws Exception {
        // Given
        Long id = 1L;
        MarcacionRequest request = new MarcacionRequest(
                1L,
                LocalDate.of(2025, 1, 15),
                LocalTime.of(8, 15),
                "ENTRADA",
                "APP"
        );

        MarcacionDTO response = new MarcacionDTO(
                1L,
                1L,
                LocalDate.of(2025, 1, 15),
                LocalTime.of(8, 15),
                "ENTRADA",
                "APP"
        );

        when(marcacionService.update(eq(id), any(MarcacionRequest.class))).thenReturn(response);

        // When & Then
        mockMvc.perform(put("/api/marcaciones/{id}", id)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idMarc").value(1L))
                .andExpect(jsonPath("$.idEmpleado").value(1L))
                .andExpect(jsonPath("$.hora").value("08:15:00"))
                .andExpect(jsonPath("$.origen").value("APP"));
    }

    @Test
    void deleteMarcacion_ShouldReturnNoContent() throws Exception {
        // Given
        Long id = 1L;

        // When & Then
        mockMvc.perform(delete("/api/marcaciones/{id}", id)
                        .with(csrf()))
                .andExpect(status().isNoContent());
    }

    @Test
    void findByIdMarcacion_ShouldReturnMarcacion() throws Exception {
        // Given
        Long id = 1L;
        MarcacionDTO response = new MarcacionDTO(
                1L,
                1L,
                LocalDate.of(2025, 1, 15),
                LocalTime.of(8, 0),
                "ENTRADA",
                "RELOJ"
        );

        when(marcacionService.findById(id)).thenReturn(response);

        // When & Then
        mockMvc.perform(get("/api/marcaciones/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idMarc").value(1L))
                .andExpect(jsonPath("$.idEmpleado").value(1L))
                .andExpect(jsonPath("$.fecha").value("2025-01-15"));
    }

    @Test
    void findAllMarcaciones_ShouldReturnPageOfMarcaciones() throws Exception {
        // Given
        List<MarcacionDTO> marcaciones = List.of(
                new MarcacionDTO(1L, 1L, LocalDate.of(2025, 1, 15), LocalTime.of(8, 0), "ENTRADA", "RELOJ"),
                new MarcacionDTO(2L, 1L, LocalDate.of(2025, 1, 15), LocalTime.of(17, 0), "SALIDA", "RELOJ")
        );
        Page<MarcacionDTO> page = new PageImpl<>(marcaciones, PageRequest.of(0, 10), marcaciones.size());

        when(marcacionService.findAll(any(Pageable.class))).thenReturn(page);

        // When & Then
        mockMvc.perform(get("/api/marcaciones"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0].idMarc").value(1L))
                .andExpect(jsonPath("$.content[1].idMarc").value(2L));
    }

    @Test
    void findByEmpleadoAndFecha_ShouldReturnListOfMarcaciones() throws Exception {
        // Given
        Long idEmpleado = 1L;
        LocalDate fecha = LocalDate.of(2025, 1, 15);
        List<MarcacionDTO> marcaciones = List.of(
                new MarcacionDTO(1L, 1L, fecha, LocalTime.of(8, 0), "ENTRADA", "RELOJ"),
                new MarcacionDTO(2L, 1L, fecha, LocalTime.of(17, 0), "SALIDA", "RELOJ")
        );

        when(marcacionService.findByEmpleadoAndFecha(idEmpleado, fecha)).thenReturn(marcaciones);

        // When & Then
        mockMvc.perform(get("/api/marcaciones/empleado/{idEmpleado}/fecha/{fecha}", idEmpleado, fecha))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].tipo").value("ENTRADA"))
                .andExpect(jsonPath("$[1].tipo").value("SALIDA"));
    }

    @Test
    void findByEmpleadoAndRango_ShouldReturnPageOfMarcaciones() throws Exception {
        // Given
        Long idEmpleado = 1L;
        LocalDate desde = LocalDate.of(2025, 1, 1);
        LocalDate hasta = LocalDate.of(2025, 1, 31);
        List<MarcacionDTO> marcaciones = List.of(
                new MarcacionDTO(1L, 1L, LocalDate.of(2025, 1, 15), LocalTime.of(8, 0), "ENTRADA", "RELOJ")
        );
        Page<MarcacionDTO> page = new PageImpl<>(marcaciones, PageRequest.of(0, 10), marcaciones.size());

        when(marcacionService.findByEmpleadoAndRango(eq(idEmpleado), eq(desde), eq(hasta), any(Pageable.class)))
                .thenReturn(page);

        // When & Then
        mockMvc.perform(get("/api/marcaciones/empleado/{idEmpleado}/rango", idEmpleado)
                        .param("desde", "2025-01-01")
                        .param("hasta", "2025-01-31"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0].idEmpleado").value(1L));
    }

    @Test
    void calcularHorasTrabajadas_ShouldReturnHours() throws Exception {
        // Given
        Long idEmpleado = 1L;
        LocalDate fecha = LocalDate.of(2025, 1, 15);
        Long horasTrabajadas = 8L;

        when(marcacionService.calcularHorasTrabajadas(idEmpleado, fecha)).thenReturn(horasTrabajadas);

        // When & Then
        mockMvc.perform(get("/api/marcaciones/empleado/{idEmpleado}/fecha/{fecha}/horas", idEmpleado, fecha))
                .andExpect(status().isOk())
                .andExpect(content().string("8"));
    }

    @Test
    void evaluarAsistenciaMarcacion_ShouldReturnEvaluationResult() throws Exception {
        // Given
        EvaluarAsistenciaMarcacionRequest request = new EvaluarAsistenciaMarcacionRequest(
                1L,
                LocalDate.of(2025, 1, 15),
                LocalTime.of(8, 0),
                1L
        );

        ResultadoAsistencia resultado = ResultadoAsistencia.A_TIEMPO;
        EvaluarAsistenciaMarcacionResponse response = new EvaluarAsistenciaMarcacionResponse(resultado);

        when(marcacionService.evaluarAsistenciaPorEmpleadoYFecha(any(EvaluarAsistenciaMarcacionRequest.class)))
                .thenReturn(resultado);

        // When & Then
        mockMvc.perform(post("/api/marcaciones/evaluar-asistencia")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.resultado").value("A_TIEMPO"));
    }
}
