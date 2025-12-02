package org.example.apprrhh.LogSistema.application;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.example.apprrhh.LogSistema.application.dto.LogSistemaDTO;
import org.example.apprrhh.LogSistema.application.dto.LogSistemaRequest;
import org.example.apprrhh.LogSistema.application.mapper.LogSistemaMapper;
import org.example.apprrhh.LogSistema.domain.LogSistema;
import org.example.apprrhh.LogSistema.domain.LogSistemaRepository;
import org.example.apprrhh.LogSistema.infrastructure.LogSistemaException;
import org.example.apprrhh.shared.infrastructure.ValidationUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class LogSistemaService {

    private static final Logger LOGGER = LoggerFactory.getLogger(LogSistemaService.class);

    private final LogSistemaRepository repo;
    private final LogSistemaMapper mapper;
    private LogSistemaService self; // Proxy para llamadas transaccionales internas

    @Autowired
    public void setSelf(@Lazy LogSistemaService self) {
        this.self = self;
    }

    @Transactional
    public LogSistemaDTO crear(LogSistemaRequest request) {
        LogSistemaRequest safeRequest = sanitizeRequest(request);
        ValidationUtils.notBlank(safeRequest.nivel(), "El nivel es obligatorio");
        ValidationUtils.notBlank(safeRequest.modulo(), "El módulo es obligatorio");
        ValidationUtils.notBlank(safeRequest.mensaje(), "El mensaje es obligatorio");
        LocalDateTime fecha = safeRequest.fecha() != null ? safeRequest.fecha() : LocalDateTime.now();
        ValidationUtils.validarFechaNoFutura(fecha, "fecha");
        String requestId = safeRequest.requestId() != null && !safeRequest.requestId().isBlank()
                ? safeRequest.requestId()
                : MDC.get("requestId");

        LogSistema entity = mapper.toEntity(safeRequest);
        entity.setFecha(fecha);
        entity.setRequestId(requestId);
        return mapper.toDTO(repo.save(entity));
    }

    @Transactional(readOnly = true)
    public LogSistemaDTO obtener(Long id) {
        return repo.findById(id).map(mapper::toDTO)
                .orElseThrow(() -> new LogSistemaException("Log no encontrado"));
    }

    @Transactional
    public void eliminar(Long id) {
        if (repo.findById(id).isEmpty()) {
            throw new LogSistemaException("Log no encontrado");
        }
        repo.deleteById(id);
    }

    @Transactional(readOnly = true)
    public Page<LogSistemaDTO> listar(Pageable pageable) {
        return repo.findAll(pageable).map(mapper::toDTO);
    }

    @Transactional(readOnly = true)
    public Page<LogSistemaDTO> buscar(LocalDateTime desde, LocalDateTime hasta, String modulo, String nivel, Pageable pageable) {
        if (desde != null && hasta != null && desde.isAfter(hasta)) {
            throw new LogSistemaException("La fecha 'desde' no puede ser posterior a 'hasta'");
        }
        return repo.buscar(desde, hasta, modulo, nivel, pageable).map(mapper::toDTO);
    }
    @Transactional
    public void registrarError(Exception ex, HttpServletRequest request, String modulo) {
        LOGGER.debug("Entrando a registrarError en LogSistemaService");
        String usuario = null;
        try {
            var auth = org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();
            if (auth != null && auth.isAuthenticated()) {
                usuario = auth.getName();
            }
        } catch (Exception e) {
            // Se ignora la excepción porque el usuario autenticado es opcional para el log de errores
            LOGGER.debug("No se pudo obtener el usuario autenticado", e);
        }
        String requestId = request != null ? request.getHeader("X-Request-Id") : null;
        String stackTrace = getStackTrace(ex);
        String endpoint = request != null ? request.getRequestURI() : null;
        LogSistemaRequest logRequest = LogSistemaRequest.builder()
                .nivel("ERROR")
                .modulo(modulo)
                .mensaje(ex.getMessage())
                .usuarioAfectedado(usuario)
                .requestId(requestId)
                .stacktrace(stackTrace)
                .fecha(java.time.LocalDateTime.now())
                .endpoint(endpoint)
                .build();
        self.crear(logRequest); // Usar proxy para evitar problemas con transacciones
    }

    public String getStackTrace(Throwable ex) {
        java.io.StringWriter sw = new java.io.StringWriter();
        java.io.PrintWriter pw = new java.io.PrintWriter(sw);
        ex.printStackTrace(pw);
        return sw.toString();
    }
    /**
     * Sanitiza los campos String de LogSistemaRequest y devuelve un nuevo request seguro.
     */
    private LogSistemaRequest sanitizeRequest(LogSistemaRequest request) {
        String safeNivel = ValidationUtils.sanitizeXSS(request.nivel());
        String safeModulo = ValidationUtils.sanitizeXSS(request.modulo());
        String safeMensaje = ValidationUtils.sanitizeXSS(request.mensaje());
        String safeUsuario = request.usuarioAfectedado() != null ? ValidationUtils.sanitizeXSS(request.usuarioAfectedado()) : null;
        String safeRequestId = request.requestId() != null ? ValidationUtils.sanitizeXSS(request.requestId()) : null;
        String safeStacktrace = request.stacktrace() != null ? ValidationUtils.sanitizeXSS(request.stacktrace()) : null;
        String safeEndpoint = request.endpoint() != null ? ValidationUtils.sanitizeXSS(request.endpoint()) : null;
        return LogSistemaRequest.builder()
                .nivel(safeNivel)
                .modulo(safeModulo)
                .mensaje(safeMensaje)
                .usuarioAfectedado(safeUsuario)
                .requestId(safeRequestId)
                .stacktrace(safeStacktrace)
                .fecha(request.fecha())
                .endpoint(safeEndpoint)
                .build();
    }
}
