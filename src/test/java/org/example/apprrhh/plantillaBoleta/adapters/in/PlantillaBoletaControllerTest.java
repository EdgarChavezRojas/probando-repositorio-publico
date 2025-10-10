package org.example.apprrhh.plantillaBoleta.adapters.in;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.apprrhh.plantillaBoleta.application.PlantillaBoletaService;
import org.example.apprrhh.plantillaBoleta.application.dto.Columna;
import org.example.apprrhh.plantillaBoleta.application.dto.EstructuraBoleta;
import org.example.apprrhh.plantillaBoleta.application.dto.PlantillaBoletaDTO;
import org.example.apprrhh.plantillaBoleta.application.dto.PlantillaBoletaRequest;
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

@WebMvcTest(PlantillaBoletaController.class)
@WithMockUser(roles = "USER")
class PlantillaBoletaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private PlantillaBoletaService plantillaBoletaService;
    @MockBean
    private org.example.apprrhh.LogSistema.application.LogSistemaService logSistemaService;
    @MockBean
    private org.example.apprrhh.notificacion.infrastructure.AlertingService alertingService;
    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void create_ShouldReturnCreatedPlantillaBoleta() throws Exception {
        // Given
        PlantillaBoletaRequest request = new PlantillaBoletaRequest(
                "Plantilla Boleta Estándar",
                "Plantilla para boletas de pago mensuales",
                "{\"encabezado\":[\"nombre\",\"cargo\"],\"cuerpo\":[\"salario\",\"deducciones\"],\"pie\":[\"total\"]}"
        );

        PlantillaBoletaDTO response = new PlantillaBoletaDTO(
                1L,
                "Plantilla Boleta Estándar",
                "Plantilla para boletas de pago mensuales",
                "{\"encabezado\":[\"nombre\",\"cargo\"],\"cuerpo\":[\"salario\",\"deducciones\"],\"pie\":[\"total\"]}"
        );

        when(plantillaBoletaService.create(any(PlantillaBoletaRequest.class))).thenReturn(response);

        // When & Then
        mockMvc.perform(post("/api/plantilla-boleta")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.idPlantillaBoleta").value(1L))
                .andExpect(jsonPath("$.nombre").value("Plantilla Boleta Estándar"))
                .andExpect(jsonPath("$.descripcion").value("Plantilla para boletas de pago mensuales"));
    }

    @Test
    void findAll_ShouldReturnPageOfPlantillasBoleta() throws Exception {
        // Given
        List<PlantillaBoletaDTO> plantillas = List.of(
                new PlantillaBoletaDTO(1L, "Plantilla Estándar", "Descripción 1", "{}"),
                new PlantillaBoletaDTO(2L, "Plantilla Ejecutiva", "Descripción 2", "{}")
        );
        Page<PlantillaBoletaDTO> page = new PageImpl<>(plantillas, PageRequest.of(0, 10), plantillas.size());

        when(plantillaBoletaService.findAll(any(Pageable.class))).thenReturn(page);

        // When & Then
        mockMvc.perform(get("/api/plantilla-boleta"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0].nombre").value("Plantilla Estándar"))
                .andExpect(jsonPath("$.content[1].nombre").value("Plantilla Ejecutiva"));
    }

    @Test
    void findById_ShouldReturnPlantillaBoleta() throws Exception {
        // Given
        Long id = 1L;
        PlantillaBoletaDTO response = new PlantillaBoletaDTO(
                1L,
                "Plantilla Test",
                "Descripción de prueba",
                "{\"campos\":[\"nombre\",\"salario\"]}"
        );

        when(plantillaBoletaService.findById(id)).thenReturn(response);

        // When & Then
        mockMvc.perform(get("/api/plantilla-boleta/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idPlantillaBoleta").value(1L))
                .andExpect(jsonPath("$.nombre").value("Plantilla Test"));
    }

    @Test
    void delete_ShouldReturnNoContent() throws Exception {
        // Given
        Long id = 1L;

        // When & Then
        mockMvc.perform(delete("/api/plantilla-boleta/{id}", id)
                        .with(csrf()))
                .andExpect(status().isNoContent());
    }

    @Test
    void update_ShouldReturnUpdatedPlantillaBoleta() throws Exception {
        // Given
        Long id = 1L;
        PlantillaBoletaRequest request = new PlantillaBoletaRequest(
                "Plantilla Actualizada",
                "Descripción actualizada",
                "{\"nuevos_campos\":[\"bonos\",\"comisiones\"]}"
        );

        PlantillaBoletaDTO response = new PlantillaBoletaDTO(
                1L,
                "Plantilla Actualizada",
                "Descripción actualizada",
                "{\"nuevos_campos\":[\"bonos\",\"comisiones\"]}"
        );

        when(plantillaBoletaService.update(eq(id), any(PlantillaBoletaRequest.class))).thenReturn(response);

        // When & Then
        mockMvc.perform(put("/api/plantilla-boleta/{id}", id)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Plantilla Actualizada"))
                .andExpect(jsonPath("$.descripcion").value("Descripción actualizada"));
    }

    @Test
    void preview_ShouldReturnEstructuraBoleta() throws Exception {
        // Given
        Long id = 1L;
        EstructuraBoleta estructura = new EstructuraBoleta(
                List.of("Nombre", "Cargo", "Salario"),
                List.of(new Columna("Sueldo Base", "INGRESO"), new Columna("Bonos", "INGRESO"))
        );

        when(plantillaBoletaService.previsualizarPlantilla(id)).thenReturn(estructura);

        // When & Then
        mockMvc.perform(get("/api/plantilla-boleta/{id}/preview", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cabecera").isArray())
                .andExpect(jsonPath("$.detalle").isArray());
    }
}
