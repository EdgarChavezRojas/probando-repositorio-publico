package org.example.apprrhh.documento.application;

import org.example.apprrhh.documento.application.dto.DocumentoDTO;
import org.example.apprrhh.documento.application.dto.DocumentoRequest;
import org.example.apprrhh.documento.application.mapper.DocumentoMapper;
import org.example.apprrhh.documento.domain.Documento;
import org.example.apprrhh.documento.domain.DocumentoRepository;
import org.example.apprrhh.documento.domain.TipoDocumento;
import org.example.apprrhh.documento.infrastructure.DocumentoException;
import org.example.apprrhh.empleado.domain.Empleado;
import org.example.apprrhh.empleado.domain.EmpleadoRepository;
import org.example.apprrhh.notificacion.application.event.DocumentoEvent;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class DocumentoServiceTest {
    @Mock
    private DocumentoRepository repository;
    @Mock
    private EmpleadoRepository empleadoRepository;
    @Mock
    private DocumentoMapper mapper;
    @Mock
    private ApplicationEventPublisher publisher;
    @InjectMocks
    private DocumentoService service;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void crear_deberiaCrearDocumento() {
        DocumentoRequest request = mock(DocumentoRequest.class);
        Empleado empleado = mock(Empleado.class);
        Documento entity = mock(Documento.class);
        Documento saved = mock(Documento.class);
        DocumentoDTO dto = mock(DocumentoDTO.class);
        when(request.idEmpleado()).thenReturn(1L);
        when(request.tipo()).thenReturn(TipoDocumento.CONTRATO);
        when(request.ruta()).thenReturn("/tmp/doc.pdf");
        when(empleadoRepository.findById(1L)).thenReturn(Optional.of(empleado));
        when(mapper.toEntity(request)).thenReturn(entity);
        when(repository.save(entity)).thenReturn(saved);
        when(saved.getEmpleado()).thenReturn(empleado);
        when(saved.getIdDocumento()).thenReturn(10L);
        when(saved.getTipo()).thenReturn(TipoDocumento.CONTRATO);
        when(mapper.toDTO(saved)).thenReturn(dto);
        DocumentoDTO result = service.crear(request);
        assertEquals(dto, result);
        verify(publisher).publishEvent(any(DocumentoEvent.class));
    }

    @Test
    void crear_deberiaLanzarExcepcionSiEmpleadoNoExiste() {
        DocumentoRequest request = mock(DocumentoRequest.class);
        when(request.idEmpleado()).thenReturn(1L);
        when(request.tipo()).thenReturn(TipoDocumento.CONTRATO);
        when(request.ruta()).thenReturn("/tmp/doc.pdf");
        when(empleadoRepository.findById(1L)).thenReturn(Optional.empty());
        DocumentoException ex = assertThrows(DocumentoException.class, () -> service.crear(request));
        assertTrue(ex.getMessage().contains("Empleado no encontrado"));
    }

    @Test
    void obtener_deberiaRetornarDTO() {
        Documento entity = mock(Documento.class);
        DocumentoDTO dto = mock(DocumentoDTO.class);
        when(repository.findById(1L)).thenReturn(Optional.of(entity));
        when(mapper.toDTO(entity)).thenReturn(dto);
        DocumentoDTO result = service.obtener(1L);
        assertEquals(dto, result);
    }

    @Test
    void obtener_deberiaLanzarExcepcionSiNoExiste() {
        when(repository.findById(1L)).thenReturn(Optional.empty());
        DocumentoException ex = assertThrows(DocumentoException.class, () -> service.obtener(1L));
        assertTrue(ex.getMessage().startsWith("Documento no encontrado"));
    }

    @Test
    void actualizar_deberiaActualizarDocumento() {
        DocumentoRequest request = mock(DocumentoRequest.class);
        Documento existente = mock(Documento.class);
        Empleado empleado = mock(Empleado.class);
        DocumentoDTO dto = mock(DocumentoDTO.class);
        when(repository.findById(1L)).thenReturn(Optional.of(existente));
        when(existente.getEmpleado()).thenReturn(empleado);
        when(empleado.getIdEmpleado()).thenReturn(1L); // Mock explícito del ID
        when(existente.getIdDocumento()).thenReturn(1L);
        when(existente.getTipo()).thenReturn(TipoDocumento.CONTRATO);
        when(request.idEmpleado()).thenReturn(1L);
        when(request.tipo()).thenReturn(TipoDocumento.CONTRATO);
        when(request.ruta()).thenReturn("/tmp/doc.pdf");
        doNothing().when(mapper).updateFromRequest(request, existente);
        when(repository.save(existente)).thenReturn(existente);
        when(mapper.toDTO(existente)).thenReturn(dto);
        DocumentoDTO result = service.actualizar(1L, request);
        assertEquals(dto, result);
        verify(publisher).publishEvent(any(DocumentoEvent.class));
    }

    @Test
    void actualizar_deberiaLanzarExcepcionSiNoExiste() {
        DocumentoRequest request = mock(DocumentoRequest.class);
        when(request.idEmpleado()).thenReturn(1L);
        when(request.tipo()).thenReturn(TipoDocumento.CONTRATO);
        when(request.ruta()).thenReturn("/tmp/doc.pdf");
        when(repository.findById(1L)).thenReturn(Optional.empty());
        DocumentoException ex = assertThrows(DocumentoException.class, () -> service.actualizar(1L, request));
        assertTrue(ex.getMessage().startsWith("Documento no encontrado"));
    }

    @Test
    void actualizar_deberiaLanzarExcepcionSiEmpleadoNoExiste() {
        DocumentoRequest request = mock(DocumentoRequest.class);
        Documento existente = mock(Documento.class);
        when(repository.findById(1L)).thenReturn(Optional.of(existente));
        when(existente.getEmpleado()).thenReturn(mock(Empleado.class));
        when(existente.getIdDocumento()).thenReturn(1L);
        when(existente.getTipo()).thenReturn(TipoDocumento.CONTRATO);
        when(request.idEmpleado()).thenReturn(2L);
        when(request.tipo()).thenReturn(TipoDocumento.CONTRATO);
        when(request.ruta()).thenReturn("/tmp/doc.pdf");
        doNothing().when(mapper).updateFromRequest(request, existente);
        when(empleadoRepository.findById(2L)).thenReturn(Optional.empty());
        DocumentoException ex = assertThrows(DocumentoException.class, () -> service.actualizar(1L, request));
        assertTrue(ex.getMessage().contains("Empleado no encontrado"));
    }

    @Test
    void eliminar_deberiaEliminarDocumento() {
        Documento existente = mock(Documento.class);
        Empleado empleado = mock(Empleado.class);
        when(repository.findById(1L)).thenReturn(Optional.of(existente));
        when(existente.getEmpleado()).thenReturn(empleado);
        when(existente.getIdDocumento()).thenReturn(1L);
        when(existente.getTipo()).thenReturn(TipoDocumento.CONTRATO);
        doNothing().when(repository).deleteById(1L);
        service.eliminar(1L);
        verify(repository).deleteById(1L);
        verify(publisher).publishEvent(any(DocumentoEvent.class));
    }

    @Test
    void eliminar_deberiaLanzarExcepcionSiNoExiste() {
        when(repository.findById(1L)).thenReturn(Optional.empty());
        DocumentoException ex = assertThrows(DocumentoException.class, () -> service.eliminar(1L));
        assertTrue(ex.getMessage().startsWith("Documento no encontrado"));
    }

    @Test
    void listarPorEmpleado_deberiaRetornarPage() {
        Pageable pageable = mock(Pageable.class);
        Documento entity = mock(Documento.class);
        DocumentoDTO dto = mock(DocumentoDTO.class);
        Page<Documento> page = new PageImpl<>(List.of(entity));
        when(repository.findByEmpleado(1L, pageable)).thenReturn(page);
        when(mapper.toDTO(entity)).thenReturn(dto);
        Page<DocumentoDTO> result = service.listarPorEmpleado(1L, pageable);
        assertEquals(1, result.getTotalElements());
        assertEquals(dto, result.getContent().getFirst());
    }

    @Test
    void listarPorTipo_deberiaRetornarPage() {
        Pageable pageable = mock(Pageable.class);
        Documento entity = mock(Documento.class);
        DocumentoDTO dto = mock(DocumentoDTO.class);
        Page<Documento> page = new PageImpl<>(List.of(entity));
        when(repository.findByTipo(TipoDocumento.CONTRATO, pageable)).thenReturn(page);
        when(mapper.toDTO(entity)).thenReturn(dto);
        Page<DocumentoDTO> result = service.listarPorTipo(TipoDocumento.CONTRATO, pageable);
        assertEquals(1, result.getTotalElements());
        assertEquals(dto, result.getContent().getFirst());
    }

    @Test
    void obtenerPorId_deberiaRetornarDTOParaAdmin() {
        Documento entity = mock(Documento.class);
        DocumentoDTO dto = mock(DocumentoDTO.class);
        when(repository.findById(1L)).thenReturn(Optional.of(entity));
        when(mapper.toDTO(entity)).thenReturn(dto);
        when(dto.idEmpleado()).thenReturn(2L);
        DocumentoDTO result = service.obtenerPorId(1L, 99L, "ADMIN");
        assertEquals(dto, result);
    }

    @Test
    void obtenerPorId_deberiaRetornarDTOParaPropietario() {
        Documento entity = mock(Documento.class);
        DocumentoDTO dto = mock(DocumentoDTO.class);
        when(repository.findById(1L)).thenReturn(Optional.of(entity));
        when(mapper.toDTO(entity)).thenReturn(dto);
        when(dto.idEmpleado()).thenReturn(99L);
        DocumentoDTO result = service.obtenerPorId(1L, 99L, "USER");
        assertEquals(dto, result);
    }

    @Test
    void obtenerPorId_deberiaLanzarExcepcionSiNoTieneAcceso() {
        Documento entity = mock(Documento.class);
        DocumentoDTO dto = mock(DocumentoDTO.class);
        when(repository.findById(1L)).thenReturn(Optional.of(entity));
        when(mapper.toDTO(entity)).thenReturn(dto);
        when(dto.idEmpleado()).thenReturn(2L);
        DocumentoException ex = assertThrows(DocumentoException.class, () -> service.obtenerPorId(1L, 99L, "USER"));
        assertTrue(ex.getMessage().contains("Acceso denegado"));
    }

    @Test
    void listar_deberiaRetornarPageParaAdmin() {
        Pageable pageable = mock(Pageable.class);
        Documento entity = mock(Documento.class);
        DocumentoDTO dto = mock(DocumentoDTO.class);
        Page<Documento> page = new PageImpl<>(List.of(entity));
        when(repository.findAll(pageable)).thenReturn(page);
        when(mapper.toDTO(entity)).thenReturn(dto);
        Page<DocumentoDTO> result = service.listar(99L, "ADMIN", pageable);
        assertEquals(1, result.getTotalElements());
        assertEquals(dto, result.getContent().getFirst());
    }

    @Test
    void listar_deberiaRetornarPageParaUsuario() {
        Pageable pageable = mock(Pageable.class);
        Documento entity = mock(Documento.class);
        DocumentoDTO dto = mock(DocumentoDTO.class);
        Page<Documento> page = new PageImpl<>(List.of(entity));
        when(repository.findByEmpleado(99L, pageable)).thenReturn(page);
        when(mapper.toDTO(entity)).thenReturn(dto);
        Page<DocumentoDTO> result = service.listar(99L, "USER", pageable);
        assertEquals(1, result.getTotalElements());
        assertEquals(dto, result.getContent().getFirst());
    }
}
