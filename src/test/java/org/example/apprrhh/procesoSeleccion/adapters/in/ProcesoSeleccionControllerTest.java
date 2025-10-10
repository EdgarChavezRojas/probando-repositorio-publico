package org.example.apprrhh.procesoSeleccion.adapters.in;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.module.paramnames.ParameterNamesModule;
import org.example.apprrhh.procesoSeleccion.application.ProcesoSeleccionService;
import org.example.apprrhh.procesoSeleccion.application.dto.EstadoRequest;
import org.example.apprrhh.procesoSeleccion.application.dto.ProcesoSeleccionDTO;
import org.example.apprrhh.procesoSeleccion.application.dto.ProcesoSeleccionRequest;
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

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ProcesoSeleccionController.class)
@WithMockUser(roles = "USER")
class ProcesoSeleccionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ProcesoSeleccionService procesoSeleccionService;
    @MockBean
    private org.example.apprrhh.LogSistema.application.LogSistemaService logSistemaService;
    @MockBean
    private org.example.apprrhh.notificacion.infrastructure.AlertingService alertingService;
    @Autowired
    private ObjectMapper objectMapper;

    @BeforeEach
    void setup() {
        objectMapper.registerModule(new ParameterNamesModule());
    }


    @Test
    void crearProcesoSeleccion() throws Exception {
        // Given
        ProcesoSeleccionRequest request = new ProcesoSeleccionRequest(
                1L,
                2L,
                "EN_REVISION",
                80.0,
                "Observaciones de prueba"
        );

        ProcesoSeleccionDTO response = new ProcesoSeleccionDTO(
                10L,
                1L,
                2L,
                "EN_REVISION",
                80.0,
                "Observaciones de prueba"
        );

        when(procesoSeleccionService.crear(any(ProcesoSeleccionRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/proceso-seleccion")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idProceso").value(10L))
                .andExpect(jsonPath("$.idVacante").value(1L))
                .andExpect(jsonPath("$.idCandidato").value(2L))
                .andExpect(jsonPath("$.estado").value("EN_REVISION"))
                .andExpect(jsonPath("$.puntajeTotal").value(80.0))
                .andExpect(jsonPath("$.observaciones").value("Observaciones de prueba"));
    }

    @Test
    void obtener_ShouldReturnProcesoSeleccion() throws Exception {
        // Given
        Long id = 1L;
        ProcesoSeleccionDTO response = new ProcesoSeleccionDTO(
                1L,
                1L,
                1L,
                "FINALIZADO",
                92.0,
                "Proceso completado exitosamente"
        );

        when(procesoSeleccionService.obtener(id)).thenReturn(response);

        // When & Then
        mockMvc.perform(get("/api/proceso-seleccion/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idProceso").value(1L))
                .andExpect(jsonPath("$.estado").value("FINALIZADO"))
                .andExpect(jsonPath("$.puntajeTotal").value(92.0));
    }

    @Test
    void listar_ShouldReturnPageOfProcesosSeleccion() throws Exception {
        // Given
        List<ProcesoSeleccionDTO> procesos = List.of(
                new ProcesoSeleccionDTO(1L, 1L, 1L, "EN_PROCESO", 85.5, "En evaluación"),
                new ProcesoSeleccionDTO(2L, 2L, 2L, "FINALIZADO", 78.0, "Proceso completado")
        );
        Page<ProcesoSeleccionDTO> page = new PageImpl<>(procesos, PageRequest.of(0, 10), procesos.size());

        when(procesoSeleccionService.listar(any(Pageable.class))).thenReturn(page);

        // When & Then
        mockMvc.perform(get("/api/proceso-seleccion"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0].estado").value("EN_PROCESO"))
                .andExpect(jsonPath("$.content[1].estado").value("FINALIZADO"));
    }

    @Test
    void eliminar_ShouldReturnNoContent() throws Exception {
        // Given
        Long id = 1L;

        // When & Then
        mockMvc.perform(delete("/api/proceso-seleccion/{id}", id)
                        .with(csrf()))
                .andExpect(status().isNoContent());
    }

    @Test
    void actualizar_ShouldReturnUpdatedProcesoSeleccion() throws Exception {
        // Given
        Long id = 1L;
        ProcesoSeleccionRequest request = new ProcesoSeleccionRequest(
                1L,
                1L,
                "FINALIZADO",
                95.0,
                "Proceso actualizado - candidato seleccionado"
        );

        ProcesoSeleccionDTO response = new ProcesoSeleccionDTO(
                1L,
                1L,
                1L,
                "FINALIZADO",
                95.0,
                "Proceso actualizado - candidato seleccionado"
        );

        when(procesoSeleccionService.actualizar(eq(id), any(ProcesoSeleccionRequest.class))).thenReturn(response);

        // When & Then
        mockMvc.perform(put("/api/proceso-seleccion/{id}", id)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("FINALIZADO"))
                .andExpect(jsonPath("$.puntajeTotal").value(95.0))
                .andExpect(jsonPath("$.observaciones").value("Proceso actualizado - candidato seleccionado"));
    }

    @Test
    void cambiarEstado_ShouldReturnUpdatedEstado() throws Exception {
        // Given
        Long id = 1L;
        EstadoRequest request = new EstadoRequest("APROBADO");

        ProcesoSeleccionDTO response = new ProcesoSeleccionDTO(
                1L,
                1L,
                1L,
                "APROBADO",
                88.5,
                "Estado cambiado a aprobado"
        );

        when(procesoSeleccionService.cambiarEstado(eq(id), any(EstadoRequest.class))).thenReturn(response);

        // When & Then
        mockMvc.perform(put("/api/proceso-seleccion/{id}/estado", id)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("APROBADO"))
                .andExpect(jsonPath("$.idProceso").value(1L));
    }
}
