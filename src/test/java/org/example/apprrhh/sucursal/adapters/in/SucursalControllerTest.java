package org.example.apprrhh.sucursal.adapters.in;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.apprrhh.sucursal.application.SucursalService;
import org.example.apprrhh.sucursal.application.dto.SucursalDTO;
import org.example.apprrhh.sucursal.application.dto.SucursalRequest;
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

@WebMvcTest(SucursalController.class)
@WithMockUser(username = "admin", roles = {"ADMIN"})
class SucursalControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private SucursalService service;
    @MockBean
    private org.example.apprrhh.LogSistema.application.LogSistemaService logSistemaService;
    @MockBean
    private org.example.apprrhh.notificacion.infrastructure.AlertingService alertingService;
    @Autowired
    private ObjectMapper objectMapper;

    private SucursalDTO sucursalDTO;
    private SucursalRequest sucursalRequest;
    private Page<SucursalDTO> sucursalPage;

    @BeforeEach
    void setUp() {
        sucursalDTO = new SucursalDTO(
                1L, "Sucursal Central", "Av. Principal 123", "Lima", "Perú", true
        );

        sucursalRequest = new SucursalRequest(
                "Sucursal Central", "Av. Principal 123", "Lima", "Perú", true
        );

        sucursalPage = new PageImpl<>(Collections.singletonList(sucursalDTO));
    }

    @Test
    void testCrear() throws Exception {
        when(service.crear(any(SucursalRequest.class))).thenReturn(sucursalDTO);

        mockMvc.perform(post("/api/sucursales")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(sucursalRequest)))
                .andExpect(status().isCreated())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.idSucursal").value(1))
                .andExpect(jsonPath("$.nombre").value("Sucursal Central"))
                .andExpect(jsonPath("$.direccion").value("Av. Principal 123"))
                .andExpect(jsonPath("$.ciudad").value("Lima"))
                .andExpect(jsonPath("$.pais").value("Perú"))
                .andExpect(jsonPath("$.estado").value(true));

        verify(service).crear(any(SucursalRequest.class));
    }

    @Test
    void testActualizar() throws Exception {
        when(service.actualizar(eq(1L), any(SucursalRequest.class))).thenReturn(sucursalDTO);

        mockMvc.perform(put("/api/sucursales/1")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(sucursalRequest)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.idSucursal").value(1))
                .andExpect(jsonPath("$.nombre").value("Sucursal Central"));

        verify(service).actualizar(eq(1L), any(SucursalRequest.class));
    }

    @Test
    void testListar() throws Exception {
        when(service.listar(any(Pageable.class))).thenReturn(sucursalPage);

        mockMvc.perform(get("/api/sucursales")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.content[0].idSucursal").value(1))
                .andExpect(jsonPath("$.content[0].nombre").value("Sucursal Central"));

        verify(service).listar(any(Pageable.class));
    }

    @Test
    void testObtener() throws Exception {
        when(service.obtenerPorId(1L)).thenReturn(sucursalDTO);

        mockMvc.perform(get("/api/sucursales/1"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.idSucursal").value(1))
                .andExpect(jsonPath("$.nombre").value("Sucursal Central"))
                .andExpect(jsonPath("$.ciudad").value("Lima"));

        verify(service).obtenerPorId(1L);
    }

    @Test
    void testActivarSucursal() throws Exception {
        doNothing().when(service).activarSucursal(1L);

        mockMvc.perform(patch("/api/sucursales/1/activar")
                        .with(csrf()))
                .andExpect(status().isOk());

        verify(service).activarSucursal(1L);
    }

    @Test
    void testEliminar() throws Exception {
        doNothing().when(service).eliminar(1L);

        mockMvc.perform(patch("/api/sucursales/1")
                        .with(csrf()))
                .andExpect(status().isOk());

        verify(service).eliminar(1L);
    }
}
