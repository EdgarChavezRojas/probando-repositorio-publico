package org.example.apprrhh.calendarioLaboral.adapters.in;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.apprrhh.calendarioLaboral.application.CalendarioLaboralService;
import org.example.apprrhh.calendarioLaboral.application.dto.CalendarioLaboralDTO;
import org.example.apprrhh.calendarioLaboral.application.dto.CalendarioLaboralRequest;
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

import java.time.LocalDate;
import java.util.Collections;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CalendarioLaboralController.class)
@WithMockUser(roles = "USER")
class CalendarioLaboralControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private CalendarioLaboralService service;
    @MockBean
    private org.example.apprrhh.LogSistema.application.LogSistemaService logSistemaService;

    @MockBean
    private org.example.apprrhh.notificacion.infrastructure.AlertingService alertingService;
    @Autowired
    private ObjectMapper objectMapper;

    private CalendarioLaboralDTO calendarioDTO;
    private CalendarioLaboralRequest calendarioRequest;

    @BeforeEach
    void setUp() {
        calendarioDTO = new CalendarioLaboralDTO(
                1L,
                "Calendario 2024",
                "America/Lima",
                LocalDate.of(2024, 1, 1),
                LocalDate.of(2024, 12, 31)
        );

        calendarioRequest = new CalendarioLaboralRequest(
                "Calendario 2024",
                "America/Lima",
                LocalDate.of(2024, 1, 1),
                LocalDate.of(2024, 12, 31)
        );
    }

    @Test
    void crear_DeberiaCrearCalendarioLaboral() throws Exception {
        when(service.crear(any(CalendarioLaboralRequest.class))).thenReturn(calendarioDTO);

        mockMvc.perform(post("/api/calendarios")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(calendarioRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.idCal").value(1L))
                .andExpect(jsonPath("$.nombre").value("Calendario 2024"))
                .andExpect(jsonPath("$.zonaHoraria").value("America/Lima"));

        verify(service).crear(any(CalendarioLaboralRequest.class));
    }

    @Test
    void listarVigentes_DeberiaRetornarCalendariosPaginados() throws Exception {
        Page<CalendarioLaboralDTO> page = new PageImpl<>(Collections.singletonList(calendarioDTO));
        when(service.listarVigentes(any(Pageable.class))).thenReturn(page);

        mockMvc.perform(get("/api/calendarios/vigentes")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].idCal").value(1L));

        verify(service).listarVigentes(any(Pageable.class));
    }

    @Test
    void encontrarVigentes_DeberiaRetornarCalendariosPorRango() throws Exception {
        Page<CalendarioLaboralDTO> page = new PageImpl<>(Collections.singletonList(calendarioDTO));
        when(service.findVigentes(any(LocalDate.class), any(LocalDate.class), any(Pageable.class))).thenReturn(page);

        mockMvc.perform(get("/api/calendarios/encontrar")
                        .param("desde", "2024-01-01")
                        .param("hasta", "2024-12-31")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].idCal").value(1L));

        verify(service).findVigentes(any(LocalDate.class), any(LocalDate.class), any(Pageable.class));
    }

    @Test
    void cerrar_DeberiaCerrarCalendario() throws Exception {
        doNothing().when(service).closeCalendario(eq(1L), any(LocalDate.class));

        mockMvc.perform(post("/api/calendarios/1/cerrar")
                        .with(csrf())
                        .param("fechaFin", "2024-12-31"))
                .andExpect(status().isNoContent());

        verify(service).closeCalendario(eq(1L), any(LocalDate.class));
    }

    @Test
    void actualizar_DeberiaActualizarCalendario() throws Exception {
        when(service.update(eq(1L), any(CalendarioLaboralRequest.class))).thenReturn(calendarioDTO);

        mockMvc.perform(put("/api/calendarios/1")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(calendarioRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idCal").value(1L));

        verify(service).update(eq(1L), any(CalendarioLaboralRequest.class));
    }


}
