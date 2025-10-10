package org.example.apprrhh.vacante.adapters.in;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.apprrhh.vacante.application.VacanteService;
import org.example.apprrhh.vacante.application.dto.VacanteDTO;
import org.example.apprrhh.vacante.application.dto.VacanteRequest;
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

@WebMvcTest(VacanteController.class)
@WithMockUser(username = "admin", roles = {"ADMIN"})
class VacanteControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private VacanteService service;
    @MockBean
    private org.example.apprrhh.LogSistema.application.LogSistemaService logSistemaService;
    @MockBean
    private org.example.apprrhh.notificacion.infrastructure.AlertingService alertingService;
    @Autowired
    private ObjectMapper objectMapper;

    private VacanteDTO vacanteDTO;
    private VacanteRequest vacanteRequest;
    private Page<VacanteDTO> vacantePage;

    @BeforeEach
    void setUp() {
        vacanteDTO = new VacanteDTO(
                1L, 1L, 1L, "Desarrollador Java Senior",
                "Desarrollo de aplicaciones con Spring Boot", "ABIERTA"
        );

        vacanteRequest = new VacanteRequest(
                1L, 1L, "Desarrollador Java Senior",
                "Desarrollo de aplicaciones con Spring Boot", "ABIERTA"
        );

        vacantePage = new PageImpl<>(Collections.singletonList(vacanteDTO));
    }

    @Test
    void testCrear() throws Exception {
        when(service.crear(any(VacanteRequest.class))).thenReturn(vacanteDTO);

        mockMvc.perform(post("/api/vacante")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(vacanteRequest)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.idVacante").value(1))
                .andExpect(jsonPath("$.idDepartamento").value(1))
                .andExpect(jsonPath("$.idPuesto").value(1))
                .andExpect(jsonPath("$.titulo").value("Desarrollador Java Senior"))
                .andExpect(jsonPath("$.estado").value("ABIERTA"));

        verify(service).crear(any(VacanteRequest.class));
    }

    @Test
    void testObtener() throws Exception {
        when(service.obtener(1L)).thenReturn(vacanteDTO);

        mockMvc.perform(get("/api/vacante/1"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.idVacante").value(1))
                .andExpect(jsonPath("$.titulo").value("Desarrollador Java Senior"))
                .andExpect(jsonPath("$.estado").value("ABIERTA"));

        verify(service).obtener(1L);
    }

    @Test
    void testListar() throws Exception {
        when(service.listar(any(Pageable.class))).thenReturn(vacantePage);

        mockMvc.perform(get("/api/vacante")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.content[0].idVacante").value(1))
                .andExpect(jsonPath("$.content[0].titulo").value("Desarrollador Java Senior"));

        verify(service).listar(any(Pageable.class));
    }

    @Test
    void testActualizar() throws Exception {
        when(service.actualizar(eq(1L), any(VacanteRequest.class))).thenReturn(vacanteDTO);

        mockMvc.perform(put("/api/vacante/1")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(vacanteRequest)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.idVacante").value(1))
                .andExpect(jsonPath("$.titulo").value("Desarrollador Java Senior"));

        verify(service).actualizar(eq(1L), any(VacanteRequest.class));
    }

    @Test
    void testEliminar() throws Exception {
        doNothing().when(service).eliminar(1L);

        mockMvc.perform(delete("/api/vacante/1")
                        .with(csrf()))
                .andExpect(status().isNoContent());

        verify(service).eliminar(1L);
    }

    @Test
    void testBuscarPorEstado() throws Exception {
        when(service.buscarPorEstado(eq("ABIERTA"), any(Pageable.class))).thenReturn(vacantePage);

        mockMvc.perform(get("/api/vacante/estado/ABIERTA")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.content[0].idVacante").value(1))
                .andExpect(jsonPath("$.content[0].estado").value("ABIERTA"));

        verify(service).buscarPorEstado(eq("ABIERTA"), any(Pageable.class));
    }

    @Test
    void testBuscarPorTitulo() throws Exception {
        when(service.buscarPorTitulo(eq("Desarrollador"), any(Pageable.class))).thenReturn(vacantePage);

        mockMvc.perform(get("/api/vacante/buscar")
                        .param("titulo", "Desarrollador")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.content[0].idVacante").value(1))
                .andExpect(jsonPath("$.content[0].titulo").value("Desarrollador Java Senior"));

        verify(service).buscarPorTitulo(eq("Desarrollador"), any(Pageable.class));
    }

    @Test
    void testCerrarVacante() throws Exception {
        VacanteDTO vacanteCerrada = new VacanteDTO(
                1L, 1L, 1L, "Desarrollador Java Senior",
                "Desarrollo de aplicaciones con Spring Boot", "CERRADA"
        );
        when(service.cerrarVacante(1L)).thenReturn(vacanteCerrada);

        mockMvc.perform(post("/api/vacante/1/cerrar")
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.idVacante").value(1))
                .andExpect(jsonPath("$.estado").value("CERRADA"));

        verify(service).cerrarVacante(1L);
    }
}
