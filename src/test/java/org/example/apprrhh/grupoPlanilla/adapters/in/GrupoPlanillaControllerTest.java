package org.example.apprrhh.grupoPlanilla.adapters.in;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.apprrhh.grupoPlanilla.application.GrupoPlanillaService;
import org.example.apprrhh.grupoPlanilla.application.dto.GrupoPlanillaDTO;
import org.example.apprrhh.grupoPlanilla.application.dto.GrupoPlanillaRequest;
import org.example.apprrhh.grupoPlanilla.domain.TipoCiclo;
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

import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(GrupoPlanillaController.class)
class GrupoPlanillaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private GrupoPlanillaService service;
    @MockBean
    private org.example.apprrhh.LogSistema.application.LogSistemaService logSistemaService;
    @MockBean
    private org.example.apprrhh.notificacion.infrastructure.AlertingService alertingService;
    @Autowired
    private ObjectMapper objectMapper;

    private GrupoPlanillaRequest grupoRequest;
    private GrupoPlanillaDTO grupoDTO;

    @BeforeEach
    void setUp() {
        grupoRequest = new GrupoPlanillaRequest(
                1L,
                "Grupo Administración",
                "Grupo de empleados administrativos",
                TipoCiclo.MENSUAL,
                "{\"regla1\": \"valor1\"}",
                "PEN",
                Arrays.asList(1L, 2L)
        );

        grupoDTO = new GrupoPlanillaDTO(
                1L,
                1L,
                "Grupo Administración",
                "Grupo de empleados administrativos",
                TipoCiclo.MENSUAL,
                "{\"regla1\": \"valor1\"}",
                "PEN",
                List.of()
        );
    }

    @Test
    @WithMockUser(roles = "USER")
    void testCrear() throws Exception {
        when(service.crear(any(GrupoPlanillaRequest.class))).thenReturn(grupoDTO);

        mockMvc.perform(post("/api/grupo-planilla")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(grupoRequest)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.idGrupo").value(1L))
                .andExpect(jsonPath("$.nombre").value("Grupo Administración"))
                .andExpect(jsonPath("$.tipoCiclo").value("MENSUAL"))
                .andExpect(jsonPath("$.moneda").value("PEN"));

        verify(service).crear(any(GrupoPlanillaRequest.class));
    }

    @Test
    @WithMockUser(roles = "USER")
    void testActualizar() throws Exception {
        when(service.actualizar(eq(1L), any(GrupoPlanillaRequest.class))).thenReturn(grupoDTO);

        mockMvc.perform(put("/api/grupo-planilla/1")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(grupoRequest)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.idGrupo").value(1L))
                .andExpect(jsonPath("$.nombre").value("Grupo Administración"));

        verify(service).actualizar(eq(1L), any(GrupoPlanillaRequest.class));
    }

    @Test
    @WithMockUser(roles = "USER")
    void testEliminar() throws Exception {
        doNothing().when(service).eliminar(1L);

        mockMvc.perform(delete("/api/grupo-planilla/1")
                        .with(csrf()))
                .andExpect(status().isOk());

        verify(service).eliminar(1L);
    }

    @Test
    @WithMockUser(roles = "USER")
    void testObtener() throws Exception {
        when(service.obtener(1L)).thenReturn(grupoDTO);

        mockMvc.perform(get("/api/grupo-planilla/1")
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.idGrupo").value(1L))
                .andExpect(jsonPath("$.nombre").value("Grupo Administración"));

        verify(service).obtener(1L);
    }

    @Test
    @WithMockUser(roles = "USER")
    void testListar() throws Exception {
        Pageable pageable = PageRequest.of(0, 10);
        Page<GrupoPlanillaDTO> page = new PageImpl<>(List.of(grupoDTO), pageable, 1);

        when(service.listar(any(Pageable.class))).thenReturn(page);

        mockMvc.perform(get("/api/grupo-planilla")
                        .with(csrf())
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0].idGrupo").value(1L))
                .andExpect(jsonPath("$.totalElements").value(1));

        verify(service).listar(any(Pageable.class));
    }

    @Test
    @WithMockUser(roles = "USER")
    void testBuscarPorNombre() throws Exception {
        Pageable pageable = PageRequest.of(0, 10);
        Page<GrupoPlanillaDTO> page = new PageImpl<>(List.of(grupoDTO), pageable, 1);

        when(service.buscarPorNombre(eq("Administración"), any(Pageable.class))).thenReturn(page);

        mockMvc.perform(get("/api/grupo-planilla/search")
                        .with(csrf())
                        .param("nombre", "Administración")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.totalElements").value(1));

        verify(service).buscarPorNombre(eq("Administración"), any(Pageable.class));
    }

    @Test
    @WithMockUser(roles = "USER")
    void testListarPorSucursal() throws Exception {
        Pageable pageable = PageRequest.of(0, 10);
        Page<GrupoPlanillaDTO> page = new PageImpl<>(List.of(grupoDTO), pageable, 1);

        when(service.listarPorSucursal(eq(1L), any(Pageable.class))).thenReturn(page);

        mockMvc.perform(get("/api/grupo-planilla/sucursal/1")
                        .with(csrf())
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.totalElements").value(1));

        verify(service).listarPorSucursal(eq(1L), any(Pageable.class));
    }

    @Test
    @WithMockUser(roles = "USER")
    void testListarPorCiclo() throws Exception {
        Pageable pageable = PageRequest.of(0, 10);
        Page<GrupoPlanillaDTO> page = new PageImpl<>(List.of(grupoDTO), pageable, 1);

        when(service.listarPorCiclo(eq(TipoCiclo.MENSUAL), any(Pageable.class))).thenReturn(page);

        mockMvc.perform(get("/api/grupo-planilla/ciclo/MENSUAL")
                        .with(csrf())
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.totalElements").value(1));

        verify(service).listarPorCiclo(eq(TipoCiclo.MENSUAL), any(Pageable.class));
    }

    @Test
    @WithMockUser(roles = "USER")
    void testAgregarEmpleados() throws Exception {
        List<Long> empleadosIds = Arrays.asList(1L, 2L);
        when(service.agregarEmpleados(eq(1L), eq(empleadosIds))).thenReturn(grupoDTO);

        mockMvc.perform(post("/api/grupo-planilla/1/empleados/agregar")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(empleadosIds)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.idGrupo").value(1L));

        verify(service).agregarEmpleados(eq(1L), eq(empleadosIds));
    }

    @Test
    @WithMockUser(roles = "USER")
    void testQuitarEmpleados() throws Exception {
        List<Long> empleadosIds = Arrays.asList(1L, 2L);
        when(service.quitarEmpleados(eq(1L), eq(empleadosIds))).thenReturn(grupoDTO);

        mockMvc.perform(post("/api/grupo-planilla/1/empleados/quitar")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(empleadosIds)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.idGrupo").value(1L));

        verify(service).quitarEmpleados(eq(1L), eq(empleadosIds));
    }

    @Test
    @WithMockUser(roles = "USER")
    void testListarEmpleados() throws Exception {
        List<Long> empleadosIds = Arrays.asList(1L, 2L, 3L);
        when(service.listarEmpleadosIds(1L)).thenReturn(empleadosIds);

        mockMvc.perform(get("/api/grupo-planilla/1/empleados")
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0]").value(1L))
                .andExpect(jsonPath("$[1]").value(2L))
                .andExpect(jsonPath("$[2]").value(3L));

        verify(service).listarEmpleadosIds(1L);
    }
}
