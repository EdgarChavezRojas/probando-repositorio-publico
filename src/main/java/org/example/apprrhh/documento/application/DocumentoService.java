package org.example.apprrhh.documento.application;

import lombok.RequiredArgsConstructor;
import org.example.apprrhh.documento.application.dto.DocumentoDTO;
import org.example.apprrhh.documento.application.dto.DocumentoRequest;
import org.example.apprrhh.documento.application.mapper.DocumentoMapper;
import org.example.apprrhh.documento.domain.Documento;
import org.example.apprrhh.documento.domain.DocumentoRepository;
import org.example.apprrhh.documento.domain.TipoDocumento;
import org.example.apprrhh.documento.infrastructure.DocumentoException;
import org.example.apprrhh.empleado.domain.EmpleadoRepository;
import org.example.apprrhh.notificacion.application.event.DocumentoEvent;
import org.example.apprrhh.shared.infrastructure.ValidationUtils;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class DocumentoService {

    private final DocumentoRepository repository;
    private final EmpleadoRepository empleadoRepository;
    private final DocumentoMapper mapper;
    private final ApplicationEventPublisher publisher;

    @Transactional
    public DocumentoDTO crear(DocumentoRequest request) {
        validarRequest(request);

        var empleado = empleadoRepository.findById(request.idEmpleado())
                .orElseThrow(() -> new DocumentoException("Empleado no encontrado: " + request.idEmpleado()));

        Documento entity = mapper.toEntity(request);
        entity.setEmpleado(empleado);
        entity.setFechaSubida(LocalDateTime.now());

        entity = repository.save(entity);
        publisher.publishEvent(new DocumentoEvent(
                entity.getEmpleado().getIdEmpleado(),
                entity.getIdDocumento(),
                entity.getTipo().name(),
                "CREADO"
        ));
        return mapper.toDTO(entity);
    }

    @Transactional(readOnly = true)
    public DocumentoDTO obtener(Long id) {
        return mapper.toDTO(repository.findById(id)
                .orElseThrow(() -> new DocumentoException("Documento no encontrado: " + id)));
    }

    @Transactional
    public DocumentoDTO actualizar(Long id, DocumentoRequest request) {
        validarRequest(request);

        Documento existente = repository.findById(id)
                .orElseThrow(() -> new DocumentoException("Documento no encontrado: " + id));

        mapper.updateFromRequest(request, existente);

        if (request.idEmpleado() != null &&
                !request.idEmpleado().equals(existente.getEmpleado().getIdEmpleado())) {
            var nuevoEmpleado = empleadoRepository.findById(request.idEmpleado())
                    .orElseThrow(() -> new DocumentoException("Empleado no encontrado: " + request.idEmpleado()));
            existente.setEmpleado(nuevoEmpleado);
        }

        existente = repository.save(existente);
        publisher.publishEvent(new DocumentoEvent(
                existente.getEmpleado().getIdEmpleado(),
                existente.getIdDocumento(),
                existente.getTipo().name(),
                "ACTUALIZADO"
        ));
        return mapper.toDTO(existente);
    }

    @Transactional
    public void eliminar(Long id) {
        var existenteOpt = repository.findById(id);
        if (existenteOpt.isEmpty()) {
            throw new DocumentoException("Documento no encontrado: " + id);
        }
        var existente = existenteOpt.get();
        repository.deleteById(id);
        publisher.publishEvent(new DocumentoEvent(
                existente.getEmpleado().getIdEmpleado(),
                existente.getIdDocumento(),
                existente.getTipo().name(),
                "ELIMINADO"
        ));
    }

    @Transactional(readOnly = true)
    public Page<DocumentoDTO> listarPorEmpleado(Long idEmpleado, Pageable pageable) {
        return repository.findByEmpleado(idEmpleado, pageable).map(mapper::toDTO);
    }

    @Transactional(readOnly = true)
    public Page<DocumentoDTO> listarPorTipo(TipoDocumento tipo, Pageable pageable) {
        return repository.findByTipo(tipo, pageable).map(mapper::toDTO);
    }
    @Transactional(readOnly = true)
    public DocumentoDTO obtenerPorId(Long idDocumento, Long usuarioId, String rol) {
        DocumentoDTO dto = repository.findById(idDocumento)
                .map(mapper::toDTO)
                .orElseThrow(() -> new DocumentoException("Documento no encontrado"));


        if (!"ADMIN".equals(rol) && !dto.idEmpleado().equals(usuarioId)) {
            throw new DocumentoException("Acceso denegado al documento");
        }
        return dto;
    }
    @Transactional(readOnly = true)
    public Page<DocumentoDTO> listar(Long usuarioId, String rol, Pageable pageable) {
        if ("ADMIN".equals(rol)) {
            return repository.findAll(pageable).map(mapper::toDTO);
        }
        return repository.findByEmpleado(usuarioId, pageable)
                .map(mapper::toDTO);
    }
    private void validarRequest(DocumentoRequest request) {
        try {
            ValidationUtils.notNull(request.idEmpleado(), "El empleado es obligatorio");
            ValidationUtils.notNull(request.tipo(), "El tipo de documento es obligatorio");
            ValidationUtils.notBlank(request.ruta(), "La ruta del documento no puede estar vacía");
        } catch (IllegalArgumentException ex) {
            throw new DocumentoException(ex.getMessage());
        }
    }
}