package org.example.apprrhh.movVacacional.adapters.in;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.apprrhh.movVacacional.application.MovVacacionalService;
import org.example.apprrhh.movVacacional.application.dto.MovVacacionalDTO;
import org.example.apprrhh.movVacacional.application.dto.MovVacacionalRequest;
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
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(MovVacacionalController.class)
@WithMockUser(roles = "USER")
class MovVacacionalControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private MovVacacionalService movVacacionalService;
    @MockBean
    private org.example.apprrhh.LogSistema.application.LogSistemaService logSistemaService;

    @MockBean
    private org.example.apprrhh.notificacion.infrastructure.AlertingService alertingService;
    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void crear_ShouldReturnCreatedMovVacacional() throws Exception {
        // Given
        MovVacacionalRequest request = new MovVacacionalRequest(
                1L,
                1L,
                "DEVENGADO",
                15,
                LocalDate.of(2025, 1, 15),
                "SISTEMA",
                null
        );

        MovVacacionalDTO response = new MovVacacionalDTO(
                1L,
                1L,
                1L,
                "DEVENGADO",
                15,
                LocalDate.of(2025, 1, 15),
                "SISTEMA",
                null
        );

        when(movVacacionalService.crear(any(MovVacacionalRequest.class))).thenReturn(response);

        // When & Then
        mockMvc.perform(post("/mov-vacacional")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idMov").value(1L))
                .andExpect(jsonPath("$.idEmpleado").value(1L))
                .andExpect(jsonPath("$.tipo").value("DEVENGADO"))
                .andExpect(jsonPath("$.dias").value(15))
                .andExpect(jsonPath("$.origen").value("SISTEMA"));
    }

    @Test
    void obtenerPorId_ShouldReturnMovVacacional() throws Exception {
        // Given
        Long id = 1L;
        MovVacacionalDTO response = new MovVacacionalDTO(
                1L,
                1L,
                1L,
                "TOMADO",
                5,
                LocalDate.of(2025, 1, 15),
                "SOLICITUD",
                2L
        );

        when(movVacacionalService.obtenerPorId(id)).thenReturn(response);

        // When & Then
        mockMvc.perform(get("/mov-vacacional/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idMov").value(1L))
                .andExpect(jsonPath("$.tipo").value("TOMADO"))
                .andExpect(jsonPath("$.dias").value(5))
                .andExpect(jsonPath("$.idOrigen").value(2L));
    }

    @Test
    void listar_ShouldReturnPageOfMovVacacionales() throws Exception {
        // Given
        List<MovVacacionalDTO> movimientos = List.of(
                new MovVacacionalDTO(1L, 1L, 1L, "DEVENGADO", 15, LocalDate.of(2025, 1, 15), "SISTEMA", null),
                new MovVacacionalDTO(2L, 1L, 1L, "TOMADO", 5, LocalDate.of(2025, 1, 20), "SOLICITUD", 1L)
        );
        Page<MovVacacionalDTO> page = new PageImpl<>(movimientos, PageRequest.of(0, 10), movimientos.size());

        when(movVacacionalService.listar(any(Pageable.class))).thenReturn(page);

        // When & Then
        mockMvc.perform(get("/mov-vacacional")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0].tipo").value("DEVENGADO"))
                .andExpect(jsonPath("$.content[1].tipo").value("TOMADO"));
    }

    @Test
    void actualizar_ShouldReturnUpdatedMovVacacional() throws Exception {
        // Given
        Long id = 1L;
        MovVacacionalRequest request = new MovVacacionalRequest(
                1L,
                1L,
                "TOMADO",
                10,
                LocalDate.of(2025, 1, 20),
                "SOLICITUD",
                2L
        );

        MovVacacionalDTO response = new MovVacacionalDTO(
                1L,
                1L,
                1L,
                "TOMADO",
                10,
                LocalDate.of(2025, 1, 20),
                "SOLICITUD",
                2L
        );

        when(movVacacionalService.actualizar(eq(id), any(MovVacacionalRequest.class))).thenReturn(response);

        // When & Then
        mockMvc.perform(put("/mov-vacacional/{id}", id)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tipo").value("TOMADO"))
                .andExpect(jsonPath("$.dias").value(10))
                .andExpect(jsonPath("$.idOrigen").value(2L));
    }

    @Test
    void eliminar_ShouldReturnNoContent() throws Exception {
        // Given
        Long id = 1L;

        // When & Then
        mockMvc.perform(delete("/mov-vacacional/{id}", id)
                        .with(csrf()))
                .andExpect(status().isNoContent());
    }

    @Test
    void filtrarPorFechas_ShouldReturnFilteredMovimientos() throws Exception {
        // Given
        LocalDate desde = LocalDate.of(2025, 1, 1);
        LocalDate hasta = LocalDate.of(2025, 1, 31);
        List<MovVacacionalDTO> movimientos = List.of(
                new MovVacacionalDTO(1L, 1L, 1L, "DEVENGADO", 15, LocalDate.of(2025, 1, 15), "SISTEMA", null)
        );
        Page<MovVacacionalDTO> page = new PageImpl<>(movimientos, PageRequest.of(0, 10), movimientos.size());

        when(movVacacionalService.filtrarPorFechas(eq(desde), eq(hasta), any(Pageable.class))).thenReturn(page);

        // When & Then
        mockMvc.perform(get("/mov-vacacional/filtrar/fechas")
                        .param("desde", "2025-01-01")
                        .param("hasta", "2025-01-31"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0].fecha").value("2025-01-15"));
    }

    @Test
    void filtrarPorTipo_ShouldReturnFilteredByType() throws Exception {
        // Given
        String tipo = "DEVENGADO";
        List<MovVacacionalDTO> movimientos = List.of(
                new MovVacacionalDTO(1L, 1L, 1L, "DEVENGADO", 15, LocalDate.of(2025, 1, 15), "SISTEMA", null)
        );
        Page<MovVacacionalDTO> page = new PageImpl<>(movimientos, PageRequest.of(0, 10), movimientos.size());

        when(movVacacionalService.filtrarPorTipo(eq(tipo), any(Pageable.class))).thenReturn(page);

        // When & Then
        mockMvc.perform(get("/mov-vacacional/filtrar/tipo/{tipo}", tipo))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0].tipo").value("DEVENGADO"));
    }

    @Test
    void filtrarPorOrigen_ShouldReturnFilteredByOrigen() throws Exception {
        // Given
        String origen = "SISTEMA";
        List<MovVacacionalDTO> movimientos = List.of(
                new MovVacacionalDTO(1L, 1L, 1L, "DEVENGADO", 15, LocalDate.of(2025, 1, 15), "SISTEMA", null)
        );
        Page<MovVacacionalDTO> page = new PageImpl<>(movimientos, PageRequest.of(0, 10), movimientos.size());

        when(movVacacionalService.filtrarPorOrigen(eq(origen), any(Pageable.class))).thenReturn(page);

        // When & Then
        mockMvc.perform(get("/mov-vacacional/filtrar/origen/{origen}", origen))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0].origen").value("SISTEMA"));
    }

    @Test
    void listarPorEmpleado_ShouldReturnMovimientosByEmpleado() throws Exception {
        // Given
        Long idEmpleado = 1L;
        List<MovVacacionalDTO> movimientos = List.of(
                new MovVacacionalDTO(1L, 1L, 1L, "DEVENGADO", 15, LocalDate.of(2025, 1, 15), "SISTEMA", null),
                new MovVacacionalDTO(2L, 1L, 1L, "TOMADO", 5, LocalDate.of(2025, 1, 20), "SOLICITUD", 1L)
        );
        Page<MovVacacionalDTO> page = new PageImpl<>(movimientos, PageRequest.of(0, 10), movimientos.size());

        when(movVacacionalService.listarPorEmpleado(eq(idEmpleado), any(Pageable.class))).thenReturn(page);

        // When & Then
        mockMvc.perform(get("/mov-vacacional/empleado/{idEmpleado}", idEmpleado))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0].idEmpleado").value(1L))
                .andExpect(jsonPath("$.content[1].idEmpleado").value(1L));
    }
}
