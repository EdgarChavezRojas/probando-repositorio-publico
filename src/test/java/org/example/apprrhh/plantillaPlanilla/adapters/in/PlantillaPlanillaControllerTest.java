package org.example.apprrhh.plantillaPlanilla.adapters.in;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.apprrhh.plantillaPlanilla.application.PlantillaPlanillaService;
import org.example.apprrhh.plantillaPlanilla.application.dto.PlantillaPlanillaDTO;
import org.example.apprrhh.plantillaPlanilla.application.dto.PlantillaPlanillaRequest;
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

@WebMvcTest(PlantillaPlanillaController.class)
@WithMockUser(roles = "USER")
class PlantillaPlanillaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private PlantillaPlanillaService plantillaPlanillaService;
    @MockBean
    private org.example.apprrhh.LogSistema.application.LogSistemaService logSistemaService;
    @MockBean
    private org.example.apprrhh.notificacion.infrastructure.AlertingService alertingService;
    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void create_ShouldReturnCreatedPlantillaPlanilla() throws Exception {
        // Given
        PlantillaPlanillaRequest request = new PlantillaPlanillaRequest(
                "Plantilla Planilla Mensual",
                "Plantilla para planillas de pago mensuales",
                "{\"columnas\":[\"empleado\",\"salario\",\"deducciones\",\"neto\"],\"configuracion\":{\"formato\":\"mensual\"}}"
        );

        PlantillaPlanillaDTO response = new PlantillaPlanillaDTO(
                1L,
                "Plantilla Planilla Mensual",
                "Plantilla para planillas de pago mensuales",
                "{\"columnas\":[\"empleado\",\"salario\",\"deducciones\",\"neto\"],\"configuracion\":{\"formato\":\"mensual\"}}"
        );

        when(plantillaPlanillaService.create(any(PlantillaPlanillaRequest.class))).thenReturn(response);

        // When & Then
        mockMvc.perform(post("/api/plantilla-planilla")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.idPlantillaPlanilla").value(1L))
                .andExpect(jsonPath("$.nombre").value("Plantilla Planilla Mensual"))
                .andExpect(jsonPath("$.descripcion").value("Plantilla para planillas de pago mensuales"));
    }

    @Test
    void listar_ShouldReturnPageOfPlantillasPlanilla() throws Exception {
        // Given
        List<PlantillaPlanillaDTO> plantillas = List.of(
                new PlantillaPlanillaDTO(1L, "Plantilla Mensual", "Descripción 1", "{}"),
                new PlantillaPlanillaDTO(2L, "Plantilla Quincenal", "Descripción 2", "{}")
        );
        Page<PlantillaPlanillaDTO> page = new PageImpl<>(plantillas, PageRequest.of(0, 10), plantillas.size());

        when(plantillaPlanillaService.findAll(any(Pageable.class))).thenReturn(page);

        // When & Then
        mockMvc.perform(get("/api/plantilla-planilla"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0].nombre").value("Plantilla Mensual"))
                .andExpect(jsonPath("$.content[1].nombre").value("Plantilla Quincenal"));
    }

    @Test
    void get_ShouldReturnPlantillaPlanilla() throws Exception {
        // Given
        Long id = 1L;
        PlantillaPlanillaDTO response = new PlantillaPlanillaDTO(
                1L,
                "Plantilla Test",
                "Descripción de prueba",
                "{\"campos\":[\"nombre\",\"salario\",\"bonos\"]}"
        );

        when(plantillaPlanillaService.findById(id)).thenReturn(response);

        // When & Then
        mockMvc.perform(get("/api/plantilla-planilla/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idPlantillaPlanilla").value(1L))
                .andExpect(jsonPath("$.nombre").value("Plantilla Test"));
    }

    @Test
    void update_ShouldReturnUpdatedPlantillaPlanilla() throws Exception {
        // Given
        Long id = 1L;
        PlantillaPlanillaRequest request = new PlantillaPlanillaRequest(
                "Plantilla Actualizada",
                "Descripción actualizada",
                "{\"nuevos_campos\":[\"horas_extra\",\"comisiones\"]}"
        );

        PlantillaPlanillaDTO response = new PlantillaPlanillaDTO(
                1L,
                "Plantilla Actualizada",
                "Descripción actualizada",
                "{\"nuevos_campos\":[\"horas_extra\",\"comisiones\"]}"
        );

        when(plantillaPlanillaService.update(eq(id), any(PlantillaPlanillaRequest.class))).thenReturn(response);

        // When & Then
        mockMvc.perform(put("/api/plantilla-planilla/{id}", id)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Plantilla Actualizada"))
                .andExpect(jsonPath("$.descripcion").value("Descripción actualizada"));
    }

    @Test
    void delete_ShouldReturnNoContent() throws Exception {
        // Given
        Long id = 1L;

        // When & Then
        mockMvc.perform(delete("/api/plantilla-planilla/{id}", id)
                        .with(csrf()))
                .andExpect(status().isNoContent());
    }

    @Test
    void clonar_ShouldReturnClonedPlantillaPlanilla() throws Exception {
        // Given
        Long id = 1L;
        PlantillaPlanillaDTO response = new PlantillaPlanillaDTO(
                2L,
                "Plantilla Test - Copia",
                "Descripción de prueba",
                "{\"campos\":[\"nombre\",\"salario\",\"bonos\"]}"
        );

        when(plantillaPlanillaService.clonar(id)).thenReturn(response);

        // When & Then
        mockMvc.perform(post("/api/plantilla-planilla/{id}/clonar", id)
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idPlantillaPlanilla").value(2L))
                .andExpect(jsonPath("$.nombre").value("Plantilla Test - Copia"));
    }

    @Test
    void previsualizar_ShouldReturnPreview() throws Exception {
        // Given
        Long id = 1L;
        String preview = "Preview HTML content with structure";

        when(plantillaPlanillaService.previsualizar(id)).thenReturn(preview);

        // When & Then
        mockMvc.perform(get("/api/plantilla-planilla/{id}/previsualizar", id))
                .andExpect(status().isOk())
                .andExpect(content().string("Preview HTML content with structure"));
    }
}
