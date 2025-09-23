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
import org.slf4j.MDC;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service

public class LogSistemaService {

    private final LogSistemaRepository repo;
    private final LogSistemaMapper mapper;

    public LogSistemaService(LogSistemaRepository repo, LogSistemaMapper mapper) {
        this.repo = repo;
        this.mapper = mapper;
        System.out.println("[DEBUG] LogSistemaService inicializado. repo=" + repo + ", mapper=" + mapper);
    }

    @Transactional
    public LogSistemaDTO crear(LogSistemaRequest request) {
        ValidationUtils.notBlank(request.nivel(), "El nivel es obligatorio");
        ValidationUtils.notBlank(request.modulo(), "El módulo es obligatorio");
        ValidationUtils.notBlank(request.mensaje(), "El mensaje es obligatorio");
        LocalDateTime fecha = request.fecha() != null ? request.fecha() : LocalDateTime.now();
        ValidationUtils.validarFechaNoFutura(fecha, "fecha");
        String requestId = request.requestId() != null && !request.requestId().isBlank()
                ? request.requestId()
                : MDC.get("requestId");

        LogSistema entity = mapper.toEntity(request);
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
        System.out.println("[DEBUG] Entrando a registrarError en LogSistemaService");
        String usuario = null;
        try {
            var auth = org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();
            if (auth != null && auth.isAuthenticated()) {
                usuario = auth.getName();
            }
        } catch (Exception ignored) {}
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
        crear(logRequest);
    }

    public String getStackTrace(Throwable ex) {
        java.io.StringWriter sw = new java.io.StringWriter();
        java.io.PrintWriter pw = new java.io.PrintWriter(sw);
        ex.printStackTrace(pw);
        return sw.toString();
    }
}
