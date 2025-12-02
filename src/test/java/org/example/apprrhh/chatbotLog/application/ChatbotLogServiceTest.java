package org.example.apprrhh.chatbotLog.application;

import org.example.apprrhh.chatbotLog.application.dto.*;
import org.example.apprrhh.chatbotLog.application.mapper.ChatbotLogMapper;
import org.example.apprrhh.chatbotLog.domain.ChatbotLog;
import org.example.apprrhh.chatbotLog.domain.ChatbotLogRepository;
import org.example.apprrhh.chatbotLog.infrastructure.ChatbotLogException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.lang.reflect.Field;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

import static org.mockito.Mockito.*;

class ChatbotLogServiceTest {
    @Mock
    private ChatbotLogRepository repository;
    @Mock
    private ChatbotLogMapper mapper;
    @InjectMocks
    private ChatbotLogService service;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void crearShouldSaveAndReturnDTO() {
        ChatbotLogRequest request = mock(ChatbotLogRequest.class);
        ChatbotLog entity = mock(ChatbotLog.class);
        ChatbotLogDTO dto = mock(ChatbotLogDTO.class);
        when(request.pregunta()).thenReturn("¿Qué es Java?");
        when(request.respuesta()).thenReturn("Un lenguaje de programación.");
        when(mapper.toEntity(request)).thenReturn(entity);
        when(repository.save(entity)).thenReturn(entity);
        when(mapper.toDTO(entity)).thenReturn(dto);
        ChatbotLogDTO result = service.crear(request);
        assertEquals(dto, result);
    }

    @Test
    void crearShouldThrowIfPreguntaVacia() {
        ChatbotLogRequest request = mock(ChatbotLogRequest.class);
        when(request.pregunta()).thenReturn("");
        when(request.respuesta()).thenReturn("Respuesta");
        ChatbotLogException ex = assertThrows(ChatbotLogException.class, () -> service.crear(request));
        assertTrue(ex.getMessage().contains("pregunta"));
    }

    @Test
    void crearShouldThrowIfRespuestaVacia() {
        ChatbotLogRequest request = mock(ChatbotLogRequest.class);
        when(request.pregunta()).thenReturn("Pregunta");
        when(request.respuesta()).thenReturn("");
        ChatbotLogException ex = assertThrows(ChatbotLogException.class, () -> service.crear(request));
        assertTrue(ex.getMessage().contains("respuesta"));
    }

    @Test
    void listarShouldReturnPageOfDTOs() {
        Pageable pageable = PageRequest.of(0, 10);
        ChatbotLog entity = mock(ChatbotLog.class);
        ChatbotLogDTO dto = mock(ChatbotLogDTO.class);
        Page<ChatbotLog> page = new PageImpl<>(List.of(entity));
        when(repository.findAll(pageable)).thenReturn(page);
        when(mapper.toDTO(entity)).thenReturn(dto);
        Page<ChatbotLogDTO> result = service.listar(pageable);
        assertEquals(1, result.getTotalElements());
        assertEquals(dto, result.getContent().getFirst());
    }

    @Test
    void obtenerPorIdShouldReturnDTOIfExists() {
        ChatbotLog entity = mock(ChatbotLog.class);
        ChatbotLogDTO dto = mock(ChatbotLogDTO.class);
        when(repository.findById(1L)).thenReturn(Optional.of(entity));
        when(mapper.toDTO(entity)).thenReturn(dto);
        ChatbotLogDTO result = service.obtenerPorId(1L);
        assertEquals(dto, result);
    }

    @Test
    void obtenerPorIdShouldThrowIfNotExists() {
        when(repository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(ChatbotLogException.class, () -> service.obtenerPorId(1L));
    }

    @Test
    void actualizarShouldUpdateAndReturnDTO() {
        ChatbotLogRequest request = mock(ChatbotLogRequest.class);
        ChatbotLog existente = mock(ChatbotLog.class);
        ChatbotLogDTO dto = mock(ChatbotLogDTO.class);
        when(request.pregunta()).thenReturn("Nueva pregunta");
        when(request.respuesta()).thenReturn("Nueva respuesta");
        when(request.fuentesCitadas()).thenReturn("fuente");
        when(repository.findById(1L)).thenReturn(Optional.of(existente));
        when(repository.save(existente)).thenReturn(existente);
        when(mapper.toDTO(existente)).thenReturn(dto);
        ChatbotLogDTO result = service.actualizar(1L, request);
        verify(existente).setPregunta("Nueva pregunta");
        verify(existente).setRespuesta("Nueva respuesta");
        verify(existente).setFuentesCitadas("fuente");
        assertEquals(dto, result);
    }

    @Test
    void actualizarShouldThrowIfNotExists() {
        ChatbotLogRequest request = mock(ChatbotLogRequest.class);
        when(repository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(ChatbotLogException.class, () -> service.actualizar(1L, request));
    }

    @Test
    void eliminarShouldDeleteIfExists() {
        ChatbotLog existente = mock(ChatbotLog.class);
        when(repository.findById(1L)).thenReturn(Optional.of(existente));
        service.eliminar(1L);
        verify(repository).deleteById(1L);
    }

    @Test
    void eliminarShouldThrowIfNotExists() {
        when(repository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(ChatbotLogException.class, () -> service.eliminar(1L));
    }

    @Test
    void filtrarPorUsuarioShouldReturnPage() {
        Pageable pageable = PageRequest.of(0, 10);
        ChatbotLog entity = mock(ChatbotLog.class);
        ChatbotLogDTO dto = mock(ChatbotLogDTO.class);
        Page<ChatbotLog> page = new PageImpl<>(List.of(entity));
        when(repository.findByUsuario(1L, pageable)).thenReturn(page);
        when(mapper.toDTO(entity)).thenReturn(dto);
        Page<ChatbotLogDTO> result = service.filtrarPorUsuario(1L, pageable);
        assertEquals(1, result.getTotalElements());
        assertEquals(dto, result.getContent().getFirst());
    }

    @Test
    void filtrarPorFechasShouldReturnPage() {
        Pageable pageable = PageRequest.of(0, 10);
        ChatbotLog entity = mock(ChatbotLog.class);
        ChatbotLogDTO dto = mock(ChatbotLogDTO.class);
        Page<ChatbotLog> page = new PageImpl<>(List.of(entity));
        LocalDateTime inicio = LocalDateTime.now().minusDays(1);
        LocalDateTime fin = LocalDateTime.now();
        when(repository.findByRangoFechas(inicio, fin, pageable)).thenReturn(page);
        when(mapper.toDTO(entity)).thenReturn(dto);
        Page<ChatbotLogDTO> result = service.filtrarPorFechas(inicio, fin, pageable);
        assertEquals(1, result.getTotalElements());
        assertEquals(dto, result.getContent().getFirst());
    }

    @Test
    void buscarPorPreguntaShouldReturnPage() {
        Pageable pageable = PageRequest.of(0, 10);
        ChatbotLog entity = mock(ChatbotLog.class);
        ChatbotLogDTO dto = mock(ChatbotLogDTO.class);
        Page<ChatbotLog> page = new PageImpl<>(List.of(entity));
        when(repository.buscarPorPregunta("java", pageable)).thenReturn(page);
        when(mapper.toDTO(entity)).thenReturn(dto);
        Page<ChatbotLogDTO> result = service.buscarPorPregunta("java", pageable);
        assertEquals(1, result.getTotalElements());
        assertEquals(dto, result.getContent().getFirst());
    }

    @Test
    void topUsuariosActivosShouldReturnList() {
        Object[] fila = new Object[]{1L, 10L};
        List<Object[]> lista = java.util.Collections.singletonList(fila);
        when(repository.topUsuariosActivos()).thenReturn(lista);
        List<Object[]> result = service.topUsuariosActivos();
        assertEquals(lista, result);
    }

    @Test
    void preguntasFrecuentesShouldReturnList() {
        Object[] fila = new Object[]{"¿Qué es Java?", 5L};
        List<Object[]> lista = java.util.Collections.singletonList(fila);
        when(repository.preguntasFrecuentes()).thenReturn(lista);
        List<Object[]> result = service.preguntasFrecuentes();
        assertEquals(lista, result);
    }

    @Test
    void exportarCSVShouldReturnCSVString() {
        Pageable pageable = PageRequest.of(0, 10);
        ChatbotLogDTO dto = mock(ChatbotLogDTO.class);
        when(dto.idChat()).thenReturn(1L);
        when(dto.idUsuario()).thenReturn(2L);
        when(dto.pregunta()).thenReturn("¿Qué es Java?");
        when(dto.respuesta()).thenReturn("Un lenguaje de programación.");
        when(dto.fuentesCitadas()).thenReturn("fuente");
        when(dto.ts()).thenReturn(LocalDateTime.parse("2025-09-10T10:00:00"));
        Page<ChatbotLogDTO> page = new PageImpl<>(List.of(dto));
        // Crear el spy pasando el mismo spy como self
        ChatbotLogService spyService = spy(new ChatbotLogService(repository, mapper));
        doReturn(page).when(spyService).listar(pageable);
        // Inyectar el spy en el campo self
        try {
            Field selfField = ChatbotLogService.class.getDeclaredField("self");
            selfField.setAccessible(true);
            selfField.set(spyService, spyService);
        } catch (Exception e) {
            fail("No se pudo inyectar el campo self: %s".formatted(e.getMessage()));
        }
        String csv = spyService.exportarCSV(pageable);
        assertTrue(csv.contains("ID,Usuario,Pregunta,Respuesta,Fuentes,Fecha"));
        assertTrue(csv.contains("¿Qué es Java?"));
    }

    @Test
    void detectarPreguntasRecurrentesShouldReturnList() {
        LocalDateTime desde = LocalDateTime.now().minusDays(10);
        LocalDateTime hasta = LocalDateTime.now();
        List<AlertaPreguntaDTO> lista = List.of(mock(AlertaPreguntaDTO.class));
        when(repository.detectarPreguntasRecurrentes(desde, hasta, 3L)).thenReturn(lista);
        List<AlertaPreguntaDTO> result = service.detectarPreguntasRecurrentes(desde, hasta, 3L);
        assertEquals(lista, result);
    }

    @Test
    void obtenerConteoPorDiaShouldReturnList() {
        List<ConteoTemporalView> lista = List.of(mock(ConteoTemporalView.class));
        when(repository.conteoPorDia()).thenReturn(lista);
        List<ConteoTemporalView> result = service.obtenerConteoPorDia();
        assertEquals(lista, result);
    }
}
