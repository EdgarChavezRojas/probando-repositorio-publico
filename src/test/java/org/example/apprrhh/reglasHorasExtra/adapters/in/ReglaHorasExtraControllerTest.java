package org.example.apprrhh.reglasHorasExtra.adapters.in;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.apprrhh.reglasHorasExtra.application.ReglaHorasExtraService;
import org.example.apprrhh.reglasHorasExtra.application.dto.CalculoHorasExtraDTO;
import org.example.apprrhh.reglasHorasExtra.application.dto.CalculoRequest;
import org.example.apprrhh.reglasHorasExtra.application.dto.ReglaHorasExtraDTO;
import org.example.apprrhh.reglasHorasExtra.application.dto.ReglaHorasExtraRequest;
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
import java.util.Optional;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ReglaHorasExtraController.class)
@WithMockUser(username = "admin", roles = {"ADMIN"})
class ReglaHorasExtraControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ReglaHorasExtraService reglaService;
    @MockBean
    private org.example.apprrhh.LogSistema.application.LogSistemaService logSistemaService;
    @MockBean
    private org.example.apprrhh.notificacion.infrastructure.AlertingService alertingService;
    @Autowired
    private ObjectMapper objectMapper;

    private ReglaHorasExtraDTO reglaDTO;
    private ReglaHorasExtraRequest reglaRequest;
    private Page<ReglaHorasExtraDTO> reglaPage;
    private CalculoHorasExtraDTO calculoDTO;
    private CalculoRequest calculoRequest;

    @BeforeEach
    void setUp() {
        reglaDTO = new ReglaHorasExtraDTO(
                1L, "LABORAL", 480, 1.5, 600
        );

        reglaRequest = new ReglaHorasExtraRequest(
                "LABORAL", 480, 1.5, 600
        );

        reglaPage = new PageImpl<>(Arrays.asList(reglaDTO));

        calculoDTO = new CalculoHorasExtraDTO(
                120, 1.5, 150.0, reglaDTO
        );

        calculoRequest = new CalculoRequest(
                600, "LABORAL", 25.0
        );
    }

    @Test
    void testGetAll() throws Exception {
        when(reglaService.findAll(any(Pageable.class))).thenReturn(reglaPage);

        mockMvc.perform(get("/api/reglas-horas-extra")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.content[0].idHorasExtra").value(1))
                .andExpect(jsonPath("$.content[0].diaTipo").value("LABORAL"))
                .andExpect(jsonPath("$.content[0].factor").value(1.5));

        verify(reglaService).findAll(any(Pageable.class));
    }

    @Test
    void testGetById() throws Exception {
        when(reglaService.findById(1L)).thenReturn(Optional.of(reglaDTO));

        mockMvc.perform(get("/api/reglas-horas-extra/1"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.idHorasExtra").value(1))
                .andExpect(jsonPath("$.diaTipo").value("LABORAL"))
                .andExpect(jsonPath("$.umbralMin").value(480))
                .andExpect(jsonPath("$.factor").value(1.5));

        verify(reglaService).findById(1L);
    }

    @Test
    void testGetByIdNotFound() throws Exception {
        when(reglaService.findById(1L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/reglas-horas-extra/1"))
                .andExpect(status().isNotFound());

        verify(reglaService).findById(1L);
    }

    @Test
    void testCreate() throws Exception {
        when(reglaService.create(any(ReglaHorasExtraRequest.class))).thenReturn(reglaDTO);

        mockMvc.perform(post("/api/reglas-horas-extra")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(reglaRequest)))
                .andExpect(status().isCreated())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.idHorasExtra").value(1))
                .andExpect(jsonPath("$.diaTipo").value("LABORAL"))
                .andExpect(jsonPath("$.factor").value(1.5));

        verify(reglaService).create(any(ReglaHorasExtraRequest.class));
    }

    @Test
    void testUpdate() throws Exception {
        when(reglaService.update(eq(1L), any(ReglaHorasExtraRequest.class))).thenReturn(Optional.of(reglaDTO));

        mockMvc.perform(put("/api/reglas-horas-extra/1")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(reglaRequest)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.idHorasExtra").value(1));

        verify(reglaService).update(eq(1L), any(ReglaHorasExtraRequest.class));
    }

    @Test
    void testUpdateNotFound() throws Exception {
        when(reglaService.update(eq(1L), any(ReglaHorasExtraRequest.class))).thenReturn(Optional.empty());

        mockMvc.perform(put("/api/reglas-horas-extra/1")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(reglaRequest)))
                .andExpect(status().isNotFound());

        verify(reglaService).update(eq(1L), any(ReglaHorasExtraRequest.class));
    }

    @Test
    void testDelete() throws Exception {
        doNothing().when(reglaService).deleteById(1L);

        mockMvc.perform(delete("/api/reglas-horas-extra/1")
                        .with(csrf()))
                .andExpect(status().isNoContent());

        verify(reglaService).deleteById(1L);
    }

    @Test
    void testGetByDiaTipo() throws Exception {
        when(reglaService.findByDiaTipo("LABORAL")).thenReturn(reglaDTO);

        mockMvc.perform(get("/api/reglas-horas-extra/tipo/LABORAL"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.idHorasExtra").value(1))
                .andExpect(jsonPath("$.diaTipo").value("LABORAL"));

        verify(reglaService).findByDiaTipo("LABORAL");
    }

    @Test
    void testCalcularPago() throws Exception {
        when(reglaService.calcularPago(any(CalculoRequest.class))).thenReturn(calculoDTO);

        mockMvc.perform(post("/api/reglas-horas-extra/calcular")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(calculoRequest)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.minutosExtra").value(120))
                .andExpect(jsonPath("$.factorAplicado").value(1.5))
                .andExpect(jsonPath("$.pagoExtra").value(150.0))
                .andExpect(jsonPath("$.reglaAplicada.idHorasExtra").value(1));

        verify(reglaService).calcularPago(any(CalculoRequest.class));
    }
}
