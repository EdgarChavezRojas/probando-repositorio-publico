package org.example.apprrhh.beneficio.adapters.in;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.apprrhh.beneficio.application.BeneficioService;
import org.example.apprrhh.beneficio.application.dto.BeneficioDTO;
import org.example.apprrhh.beneficio.application.dto.BeneficioRequest;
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
import java.util.Collections;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(BeneficioController.class)
@WithMockUser(roles = "USER")
class BeneficioControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private BeneficioService beneficioService;

    @MockBean
    private org.example.apprrhh.LogSistema.application.LogSistemaService logSistemaService;

    @MockBean
    private org.example.apprrhh.notificacion.infrastructure.AlertingService alertingService;
    @Autowired
    private ObjectMapper objectMapper;

    private BeneficioDTO beneficioDTO;
    private BeneficioRequest beneficioRequest;

    @BeforeEach
    void setUp() {
        beneficioDTO = new BeneficioDTO(
                1L,
                "Seguro médico",
                "Seguro médico completo",
                "SALUD"
        );

        beneficioRequest = new BeneficioRequest(
                "Seguro médico",
                "Seguro médico completo",
                "SALUD"
        );
    }

    @Test
    void getAll_DeberiaRetornarTodosLosBeneficios() throws Exception {
        Page<BeneficioDTO> page = new PageImpl<>(Collections.singletonList(beneficioDTO));
        when(beneficioService.findAll(any(Pageable.class))).thenReturn(page.getContent());

        mockMvc.perform(get("/api/beneficios")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].idBeneficio").value(1L))
                .andExpect(jsonPath("$[0].nombre").value("Seguro médico"));

        verify(beneficioService).findAll(any(Pageable.class));
    }

    @Test
    void getById_DeberiaRetornarBeneficioPorId() throws Exception {
        when(beneficioService.findById(1L)).thenReturn(Optional.of(beneficioDTO));

        mockMvc.perform(get("/api/beneficios/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idBeneficio").value(1L))
                .andExpect(jsonPath("$.nombre").value("Seguro médico"));

        verify(beneficioService).findById(1L);
    }

    @Test
    void getById_DeberiaRetornar404CuandoNoExiste() throws Exception {
        when(beneficioService.findById(1L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/beneficios/1"))
                .andExpect(status().isNotFound());

        verify(beneficioService).findById(1L);
    }

    @Test
    void getByNombre_DeberiaRetornarBeneficiosPorNombre() throws Exception {
        Page<BeneficioDTO> page = new PageImpl<>(Collections.singletonList(beneficioDTO));
        when(beneficioService.searchByNombre(eq("Seguro"), any(Pageable.class))).thenReturn(page);

        mockMvc.perform(get("/api/beneficios/buscar/Seguro")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].idBeneficio").value(1L))
                .andExpect(jsonPath("$.content[0].nombre").value("Seguro médico"));

        verify(beneficioService).searchByNombre(eq("Seguro"), any(Pageable.class));
    }

    @Test
    void getByTipos_DeberiaRetornarBeneficiosPorTipo() throws Exception {
        Page<BeneficioDTO> page = new PageImpl<>(Collections.singletonList(beneficioDTO));
        when(beneficioService.searchByTipo(eq("SALUD"), any(Pageable.class))).thenReturn(page);

        mockMvc.perform(get("/api/beneficios/tipo/SALUD")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].idBeneficio").value(1L))
                .andExpect(jsonPath("$.content[0].nombre").value("Seguro médico"));

        verify(beneficioService).searchByTipo(eq("SALUD"), any(Pageable.class));
    }

    @Test
    void create_DeberiaCrearBeneficio() throws Exception {
        when(beneficioService.create(any(BeneficioRequest.class))).thenReturn(beneficioDTO);

        mockMvc.perform(post("/api/beneficios")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(beneficioRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.idBeneficio").value(1L))
                .andExpect(jsonPath("$.nombre").value("Seguro médico"));

        verify(beneficioService).create(any(BeneficioRequest.class));
    }

    @Test
    void update_DeberiaActualizarBeneficio() throws Exception {
        when(beneficioService.update(eq(1L), any(BeneficioRequest.class))).thenReturn(Optional.of(beneficioDTO));

        mockMvc.perform(put("/api/beneficios/1")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(beneficioRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idBeneficio").value(1L));

        verify(beneficioService).update(eq(1L), any(BeneficioRequest.class));
    }

    @Test
    void update_DeberiaRetornar404CuandoNoExiste() throws Exception {
        when(beneficioService.update(eq(1L), any(BeneficioRequest.class))).thenReturn(Optional.empty());

        mockMvc.perform(put("/api/beneficios/1")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(beneficioRequest)))
                .andExpect(status().isNotFound());

        verify(beneficioService).update(eq(1L), any(BeneficioRequest.class));
    }

    @Test
    void delete_DeberiaEliminarBeneficio() throws Exception {
        doNothing().when(beneficioService).deleteById(1L);

        mockMvc.perform(delete("/api/beneficios/1")
                        .with(csrf()))
                .andExpect(status().isNoContent());

        verify(beneficioService).deleteById(1L);
    }
}
