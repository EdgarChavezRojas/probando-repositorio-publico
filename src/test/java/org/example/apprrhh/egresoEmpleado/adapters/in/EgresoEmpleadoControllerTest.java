package org.example.apprrhh.egresoEmpleado.adapters.in;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.apprrhh.egresoEmpleado.application.EgresoEmpleadoService;
import org.example.apprrhh.egresoEmpleado.application.dto.EgresoEmpleadoDTO;
import org.example.apprrhh.egresoEmpleado.application.dto.EgresoEmpleadoRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(EgresoEmpleadoController.class)
@WithMockUser(authorities = {"ROLE_USER"})
class EgresoEmpleadoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private EgresoEmpleadoService service;
    @MockBean
    private org.example.apprrhh.LogSistema.application.LogSistemaService logSistemaService;

    @MockBean
    private org.example.apprrhh.notificacion.infrastructure.AlertingService alertingService;
    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void testCrear() throws Exception {
        EgresoEmpleadoRequest request = new EgresoEmpleadoRequest(1L, 1L, "2024-01", BigDecimal.valueOf(500000), "Finiquito", "PENDIENTE");
        EgresoEmpleadoDTO response = new EgresoEmpleadoDTO(1L, 1L, 1L, "2024-01", BigDecimal.valueOf(500000), "Finiquito", "PENDIENTE");

        when(service.crear(any(EgresoEmpleadoRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/egreso-empleado")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idEgreso").value(1L))
                .andExpect(jsonPath("$.idEmpleado").value(1L))
                .andExpect(jsonPath("$.monto").value(500000));
    }

    @Test
    void testActualizar() throws Exception {
        EgresoEmpleadoRequest request = new EgresoEmpleadoRequest(1L, 1L, "2024-01", BigDecimal.valueOf(600000), "Finiquito actualizado", "APROBADO");
        EgresoEmpleadoDTO response = new EgresoEmpleadoDTO(1L, 1L, 1L, "2024-01", BigDecimal.valueOf(600000), "Finiquito actualizado", "APROBADO");

        when(service.actualizar(eq(1L), any(EgresoEmpleadoRequest.class))).thenReturn(response);

        mockMvc.perform(put("/api/egreso-empleado/1")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.monto").value(600000))
                .andExpect(jsonPath("$.motivo").value("Finiquito actualizado"));
    }

    @Test
    void testObtenerPorId() throws Exception {
        EgresoEmpleadoDTO response = new EgresoEmpleadoDTO(1L, 1L, 1L, "2024-01", BigDecimal.valueOf(500000), "Finiquito", "PENDIENTE");

        when(service.obtenerPorId(1L)).thenReturn(response);

        mockMvc.perform(get("/api/egreso-empleado/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idEgreso").value(1L))
                .andExpect(jsonPath("$.idEmpleado").value(1L));
    }

    @Test
    void testEliminar() throws Exception {
        mockMvc.perform(delete("/api/egreso-empleado/1")
                .with(csrf()))
                .andExpect(status().isNoContent());
    }

    @Test
    void testListar() throws Exception {
        List<EgresoEmpleadoDTO> egresos = Arrays.asList(
                new EgresoEmpleadoDTO(1L, 1L, 1L, "2024-01", BigDecimal.valueOf(500000), "Finiquito", "PENDIENTE"),
                new EgresoEmpleadoDTO(2L, 2L, 2L, "2024-01", BigDecimal.valueOf(300000), "Indemnización", "APROBADO")
        );
        Page<EgresoEmpleadoDTO> page = new PageImpl<>(egresos);

        when(service.listar(any(PageRequest.class))).thenReturn(page);

        mockMvc.perform(get("/api/egreso-empleado")
                .param("page", "0")
                .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0].motivo").value("Finiquito"))
                .andExpect(jsonPath("$.content[1].estado").value("APROBADO"));
    }
}
