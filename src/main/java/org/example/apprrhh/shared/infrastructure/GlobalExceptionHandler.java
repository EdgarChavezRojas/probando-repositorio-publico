package org.example.apprrhh.shared.infrastructure;

import lombok.RequiredArgsConstructor;
import org.example.apprrhh.Deduccion.infrastructure.DeduccionBusinessException;
import org.example.apprrhh.analisisSentimiento.infrastructure.AnalisisSentimientoException;
import org.example.apprrhh.asientoContable.infrastructure.AsientoContableException;
import org.example.apprrhh.beneficio.infrastructure.BeneficioBusinessException;
import org.example.apprrhh.calendarioLaboral.infrastructure.CalendarioLaboralException;
import org.example.apprrhh.candidato.infrastructure.CandidatoBusinessException;
import org.example.apprrhh.capacitacion.infrastructure.CapacitacionException;
import org.example.apprrhh.curriculumEmpleado.infrastructure.CurriculumEmpleadoException;
import org.example.apprrhh.curriculumEmpleadoEmbedding.infrastructure.CurriculumEmpleadoEmbeddingException;
import org.example.apprrhh.documento.infrastructure.DocumentoException;
import org.example.apprrhh.entrevista.infrastructure.EntrevistaException;
import org.example.apprrhh.excepcionHorario.infrastructure.ExcepcionHorarioException;
import org.example.apprrhh.flujoAprobacion.infrastructure.FlujoAprobacionException;
import org.example.apprrhh.historialAntiguedadEmp.infrastructure.HistorialAntiguedadEmpException;
import org.example.apprrhh.horarioEmpleado.infrastructure.HorarioEmpleadoException;
import org.example.apprrhh.ingresoEmpleado.infrastructure.IngresoEmpleadoException;
import org.example.apprrhh.jornadaDiaria.infrastructure.JornadaDiariaBusinessException;
import org.example.apprrhh.justificacion.infrastructure.JustificacionBusinessException;
import org.example.apprrhh.liquidacionAsistencia.infrastructure.LiquidacionAsistenciaException;
import org.example.apprrhh.marcacion.infrastructure.MarcacionBusinessException;
import org.example.apprrhh.movVacacional.infrastructure.MovVacacionalException;
import org.example.apprrhh.notificacion.infrastructure.AlertingService;
import org.example.apprrhh.okr.infrastructure.OkrException;
import org.example.apprrhh.optimTurnos.infrastructure.OptimTurnosException;
import org.example.apprrhh.permisoEspecial.infrastructure.PermisoEspecialException;
import org.example.apprrhh.procesoSeleccion.infrastructure.ProcesoSeleccionException;
import org.example.apprrhh.puesto.infrastructure.PuestoBusinessException;
import org.example.apprrhh.reglasHorasExtra.infrastructure.ReglaHorasExtraBusinessException;
import org.example.apprrhh.saldoVacaciones.infrastructure.SaldoVacacionesException;
import org.example.apprrhh.sucursal.infrastructure.SucursalBusinessException;
import org.example.apprrhh.notificacion.infrastructure.NotificacionException;
import org.example.apprrhh.notificacion.infrastructure.RateLimitExceededException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.nio.file.AccessDeniedException;
import java.time.Instant;

import java.util.Map;

import jakarta.servlet.http.HttpServletRequest;
import org.example.apprrhh.LogSistema.application.LogSistemaService;

import static org.example.apprrhh.shared.infrastructure.ValidationUtils.sanitizeXSS;

@RestControllerAdvice
@RequiredArgsConstructor
public class GlobalExceptionHandler {

        private final LogSistemaService logService;
        private final AlertingService alertingService;

        public record ErrorResponse(String message, ErrorCode code, Instant timestamp, Map<String, String> details) {
                public ErrorResponse {
                        message = sanitizeXSS(message);
                        if (details != null && !details.isEmpty()) {
                                details = details.entrySet().stream()
                                                .collect(java.util.stream.Collectors.toMap(
                                                                e -> sanitizeXSS(e.getKey()),
                                                                e -> sanitizeXSS(e.getValue())));
                        }
                }
        }

        @ExceptionHandler(MethodArgumentNotValidException.class)
        public ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException ex,
                        HttpServletRequest request) {
                System.out.println("[DEBUG] Entrando a handleValidation en GlobalExceptionHandler");
                logService.registrarError(ex, request, "VALIDATION");
                Map<String, String> details = ex.getBindingResult().getFieldErrors().stream()
                                .collect(java.util.stream.Collectors.toMap(
                                                FieldError::getField,
                                                fe -> java.util.Objects.toString(fe.getDefaultMessage(), ""),
                                                (a, b) -> a,
                                                java.util.LinkedHashMap::new));
                return ResponseEntity.badRequest().body(
                                new ErrorResponse("Validación fallida", ErrorCode.VALIDATION, Instant.now(), details));
        }

        @ExceptionHandler({ BadCredentialsException.class })
        public ResponseEntity<ErrorResponse> handleBadCred(BadCredentialsException ex, HttpServletRequest request) {
                logService.registrarError(ex, request, "AUTH");
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                                .body(new ErrorResponse("Credenciales inválidas", ErrorCode.UNAUTHORIZED, Instant.now(),
                                                Map.of()));
        }

        @ExceptionHandler(AccessDeniedException.class)
        public ResponseEntity<ErrorResponse> handleDenied(AccessDeniedException ex, HttpServletRequest request) {
                logService.registrarError(ex, request, "AUTH");
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                                .body(new ErrorResponse("Acceso denegado", ErrorCode.FORBIDDEN, Instant.now(),
                                                Map.of()));
        }

        @ExceptionHandler(IllegalArgumentException.class)
        public ResponseEntity<ErrorResponse> handleIllegalArg(IllegalArgumentException ex, HttpServletRequest request) {
                String modulo = request.getRequestURI();
                // Extraer clase y método del stacktrace
                StackTraceElement origin = ex.getStackTrace().length > 0 ? ex.getStackTrace()[0] : null;
                String detalle = origin != null
                                ? (origin.getClassName() + "." + origin.getMethodName() + ":" + origin.getLineNumber())
                                : "";
                // Sanitizar los valores antes de incluirlos en la respuesta
                String safeModulo = sanitizeXSS(modulo);
                String safeDetalle = sanitizeXSS(detalle);
                String safeMessage = sanitizeXSS(ex.getMessage());
                logService.registrarError(ex, request, safeModulo + " | " + safeDetalle);
                return ResponseEntity.badRequest()
                                .body(new ErrorResponse(safeMessage, ErrorCode.VALIDATION, Instant.now(),
                                                Map.of("modulo", safeModulo, "origen", safeDetalle)));
        }

        @ExceptionHandler(Exception.class)
        public ResponseEntity<ErrorResponse> handleGeneric(Exception ex, HttpServletRequest request) {
                logService.registrarError(ex, request, "GENERAL");
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                                .body(new ErrorResponse("Error interno", ErrorCode.INTERNAL, Instant.now(),
                                                Map.of("cause", ex.getClass().getSimpleName())));
        }

        @ExceptionHandler(DeduccionBusinessException.class)
        public ResponseEntity<ErrorResponse> handleDeduccionBusinessException(DeduccionBusinessException ex,
                        HttpServletRequest request) {
                logService.registrarError(ex, request, "DEDUCCION");
                return ResponseEntity.badRequest()
                                .body(new ErrorResponse(
                                                ex.getMessage(),
                                                ErrorCode.BUSINESS_RULE_VIOLATION,
                                                Instant.now(),
                                                Map.of("entity", "deduccion")));
        }

        @ExceptionHandler(PuestoBusinessException.class)
        public ResponseEntity<ErrorResponse> handlePuestoBusinessException(PuestoBusinessException ex,
                        HttpServletRequest request) {
                logService.registrarError(ex, request, "PUESTO");
                return ResponseEntity.badRequest()
                                .body(new ErrorResponse(
                                                ex.getMessage(),
                                                ErrorCode.BUSINESS_RULE_VIOLATION,
                                                Instant.now(),
                                                Map.of("entity", "puesto")));
        }

        @ExceptionHandler(SucursalBusinessException.class)
        public ResponseEntity<ErrorResponse> handleSucursalBusinessException(SucursalBusinessException ex,
                        HttpServletRequest request) {
                logService.registrarError(ex, request, "SUCURSAL");
                return ResponseEntity.badRequest()
                                .body(new ErrorResponse(
                                                ex.getMessage(),
                                                ErrorCode.BUSINESS_RULE_VIOLATION,
                                                Instant.now(),
                                                Map.of("entity", "sucursal")));
        }

        @ExceptionHandler(BeneficioBusinessException.class)
        public ResponseEntity<ErrorResponse> handleBeneficioBusinessException(BeneficioBusinessException ex,
                        HttpServletRequest request) {
                logService.registrarError(ex, request, "BENEFICIO");
                return ResponseEntity.badRequest()
                                .body(new ErrorResponse(
                                                ex.getMessage(),
                                                ErrorCode.BUSINESS_RULE_VIOLATION,
                                                Instant.now(),
                                                Map.of("entity", "beneficio")));
        }

        @ExceptionHandler(CandidatoBusinessException.class)
        public ResponseEntity<ErrorResponse> handleCandidatoBusinessException(CandidatoBusinessException ex,
                        HttpServletRequest request) {
                logService.registrarError(ex, request, "CANDIDATO");
                return ResponseEntity.badRequest()
                                .body(new ErrorResponse(
                                                ex.getMessage(),
                                                ErrorCode.BUSINESS_RULE_VIOLATION,
                                                Instant.now(),
                                                Map.of("entity", "candidato")));
        }

        @ExceptionHandler(CalendarioLaboralException.class)
        public ResponseEntity<?> handleCalendarioException(CalendarioLaboralException ex, HttpServletRequest request) {
                logService.registrarError(ex, request, "CALENDARIO_LABORAL");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of(
                                "message", ex.getMessage(),
                                "code", "CALENDARIO_ERROR",
                                "timestamp", java.time.Instant.now()));
        }

        @ExceptionHandler(ReglaHorasExtraBusinessException.class)
        public ResponseEntity<ErrorResponse> handleReglaHorasExtraBusinessException(ReglaHorasExtraBusinessException ex,
                        HttpServletRequest request) {
                logService.registrarError(ex, request, "REGLA_HORAS_EXTRA");
                return ResponseEntity.badRequest()
                                .body(new ErrorResponse(
                                                ex.getMessage(),
                                                ErrorCode.BUSINESS_RULE_VIOLATION,
                                                Instant.now(),
                                                Map.of("entity", "regla_horas_extra")));
        }

        @ExceptionHandler(FlujoAprobacionException.class)
        public ResponseEntity<Map<String, Object>> handleFlujoAprobacion(FlujoAprobacionException ex,
                        HttpServletRequest request) {
                logService.registrarError(ex, request, "FLUJO_APROBACION");
                return ResponseEntity
                                .status(HttpStatus.BAD_REQUEST)
                                .body(Map.of(
                                                "message", ex.getMessage(),
                                                "code", "FLUJO_APROBACION_ERROR",
                                                "timestamp", Instant.now().toString()));
        }

        @ExceptionHandler(ProcesoSeleccionException.class)
        public ResponseEntity<ErrorResponse> handleProcesoSeleccionBusinessException(ProcesoSeleccionException ex,
                        HttpServletRequest request) {
                System.out.println("[DEBUG] Entrando a handleProcesoSeleccionBusinessException");
                logService.registrarError(ex, request, "PROCESO_SELECCION");
                return ResponseEntity.badRequest()
                                .body(new ErrorResponse(
                                                ex.getMessage(),
                                                ErrorCode.BUSINESS_RULE_VIOLATION,
                                                Instant.now(),
                                                Map.of("entity", "proceso_seleccion")));
        }

        @ExceptionHandler(EntrevistaException.class)
        public ResponseEntity<ErrorResponse> handleEntrevistaBusinessException(EntrevistaException ex,
                        HttpServletRequest request) {
                logService.registrarError(ex, request, "ENTREVISTA");
                return ResponseEntity.badRequest()
                                .body(new ErrorResponse(
                                                ex.getMessage(),
                                                ErrorCode.BUSINESS_RULE_VIOLATION,
                                                Instant.now(),
                                                Map.of("entity", "entrevista")));
        }

        @ExceptionHandler(CurriculumEmpleadoException.class)
        public ResponseEntity<ErrorResponse> handleCurriculumEmpleadoBusinessException(CurriculumEmpleadoException ex,
                        HttpServletRequest request) {
                logService.registrarError(ex, request, "CURRICULUM_EMPLEADO");
                return ResponseEntity.badRequest()
                                .body(new ErrorResponse(
                                                ex.getMessage(),
                                                ErrorCode.BUSINESS_RULE_VIOLATION,
                                                Instant.now(),
                                                Map.of("entity", "curriculum_empleado")));
        }

        @ExceptionHandler(CurriculumEmpleadoEmbeddingException.class)
        public ResponseEntity<ErrorResponse> handleCurriculumEmpleadoEmbedding(CurriculumEmpleadoEmbeddingException ex,
                        HttpServletRequest request) {
                logService.registrarError(ex, request, "CURRICULUM_EMPLEADO_EMBEDDING");
                return ResponseEntity.badRequest()
                                .body(new ErrorResponse(
                                                ex.getMessage(),
                                                ErrorCode.BUSINESS_RULE_VIOLATION,
                                                Instant.now(),
                                                Map.of("entity", "curriculum_empleado_embedding")));
        }

        @ExceptionHandler(HorarioEmpleadoException.class)
        public ResponseEntity<ErrorResponse> handleHorarioEmpleado(HorarioEmpleadoException ex,
                        HttpServletRequest request) {
                logService.registrarError(ex, request, "HORARIO_EMPLEADO");
                return ResponseEntity.badRequest()
                                .body(new ErrorResponse(
                                                ex.getMessage(),
                                                ErrorCode.BUSINESS_RULE_VIOLATION,
                                                Instant.now(),
                                                Map.of("entity", "horario_empleado")));
        }

        @ExceptionHandler(ExcepcionHorarioException.class)
        public ResponseEntity<ErrorResponse> handleExcepcionHorario(ExcepcionHorarioException ex,
                        HttpServletRequest request) {
                logService.registrarError(ex, request, "EXCEPCION_HORARIO");
                return ResponseEntity.badRequest()
                                .body(new ErrorResponse(
                                                ex.getMessage(),
                                                ErrorCode.BUSINESS_RULE_VIOLATION,
                                                Instant.now(),
                                                Map.of("entity", "excepcion_horario")));
        }

        @ExceptionHandler(PermisoEspecialException.class)
        public ResponseEntity<ErrorResponse> handlePermisoEspecialBusinessException(PermisoEspecialException ex,
                        HttpServletRequest request) {
                logService.registrarError(ex, request, "PERMISO_ESPECIAL");
                return ResponseEntity.badRequest()
                                .body(new ErrorResponse(
                                                ex.getMessage(),
                                                ErrorCode.BUSINESS_RULE_VIOLATION,
                                                Instant.now(),
                                                Map.of("entity", "permiso_especial")));
        }

        @ExceptionHandler(MarcacionBusinessException.class)
        public ResponseEntity<ErrorResponse> handleMarcacionBusinessException(MarcacionBusinessException ex,
                        HttpServletRequest request) {
                logService.registrarError(ex, request, "MARCACION");
                return ResponseEntity.badRequest()
                                .body(new ErrorResponse(
                                                ex.getMessage(),
                                                ErrorCode.BUSINESS_RULE_VIOLATION,
                                                Instant.now(),
                                                Map.of("entity", "marcacion")));
        }

        @ExceptionHandler(JornadaDiariaBusinessException.class)
        public ResponseEntity<ErrorResponse> handleJornadaDiariaBusinessException(JornadaDiariaBusinessException ex,
                        HttpServletRequest request) {
                logService.registrarError(ex, request, "JORNADA_DIARIA");
                return ResponseEntity.badRequest()
                                .body(new ErrorResponse(
                                                ex.getMessage(),
                                                ErrorCode.BUSINESS_RULE_VIOLATION,
                                                Instant.now(),
                                                Map.of("entity", "jornada_diaria")));
        }

        @ExceptionHandler(JustificacionBusinessException.class)
        public ResponseEntity<ErrorResponse> handleJustificacionBusinessException(JustificacionBusinessException ex,
                        HttpServletRequest request) {
                logService.registrarError(ex, request, "JUSTIFICACION");
                return ResponseEntity.badRequest()
                                .body(new ErrorResponse(
                                                ex.getMessage(),
                                                ErrorCode.BUSINESS_RULE_VIOLATION,
                                                Instant.now(),
                                                Map.of("entity", "justificacion")));
        }

        @ExceptionHandler(LiquidacionAsistenciaException.class)
        public ResponseEntity<ErrorResponse> handleLiquidacionAsistenciaException(LiquidacionAsistenciaException ex,
                        HttpServletRequest request) {
                logService.registrarError(ex, request, "LIQUIDACION_ASISTENCIA");
                return ResponseEntity.badRequest()
                                .body(new ErrorResponse(
                                                ex.getMessage(),
                                                ErrorCode.BUSINESS_RULE_VIOLATION,
                                                Instant.now(),
                                                Map.of("entity", "liquidacion_asistencia")));
        }

        @ExceptionHandler(SaldoVacacionesException.class)
        public ResponseEntity<ErrorResponse> handleSaldoVacacionesException(SaldoVacacionesException ex,
                        HttpServletRequest request) {
                logService.registrarError(ex, request, "SALDO_VACACIONES");
                return ResponseEntity.badRequest()
                                .body(new ErrorResponse(
                                                ex.getMessage(),
                                                ErrorCode.BUSINESS_RULE_VIOLATION,
                                                Instant.now(),
                                                Map.of("entity", "saldo_vacaciones")));
        }

        @ExceptionHandler(MovVacacionalException.class)
        public ResponseEntity<ErrorResponse> handleMovVacacional(MovVacacionalException ex,
                        HttpServletRequest request) {
                logService.registrarError(ex, request, "MOV_VACACIONAL");
                return ResponseEntity.badRequest()
                                .body(new ErrorResponse(
                                                ex.getMessage(),
                                                ErrorCode.BUSINESS_RULE_VIOLATION,
                                                Instant.now(),
                                                Map.of("entity", "mov_vacacional")));
        }

        @ExceptionHandler(AsientoContableException.class)
        public ResponseEntity<GlobalExceptionHandler.ErrorResponse> handleAsientoContable(AsientoContableException ex,
                        HttpServletRequest request) {
                logService.registrarError(ex, request, "ASIENTO_CONTABLE");
                return ResponseEntity.badRequest().body(
                                new ErrorResponse(
                                                ex.getMessage(),
                                                ErrorCode.BUSINESS_RULE_VIOLATION,
                                                java.time.Instant.now(),
                                                java.util.Map.of("entity", "asiento_contable")));
        }

        @ExceptionHandler(HistorialAntiguedadEmpException.class)
        public ResponseEntity<GlobalExceptionHandler.ErrorResponse> handleHistAntig(HistorialAntiguedadEmpException ex,
                        HttpServletRequest request) {
                logService.registrarError(ex, request, "HISTORIAL_ANTIGUEDAD_EMP");
                return ResponseEntity.badRequest()
                                .body(new GlobalExceptionHandler.ErrorResponse(
                                                ex.getMessage(),
                                                ErrorCode.BUSINESS_RULE_VIOLATION,
                                                java.time.Instant.now(),
                                                java.util.Map.of("entity", "historial_antiguedad_emp")));
        }

        @ExceptionHandler(IngresoEmpleadoException.class)
        public ResponseEntity<ErrorResponse> handleIngresoEmpleado(IngresoEmpleadoException ex,
                        HttpServletRequest request) {
                logService.registrarError(ex, request, "INGRESO_EMPLEADO");
                return ResponseEntity.badRequest()
                                .body(new ErrorResponse(
                                                ex.getMessage(),
                                                ErrorCode.BUSINESS_RULE_VIOLATION,
                                                java.time.Instant.now(),
                                                java.util.Map.of("entity", "ingreso_empleado")));
        }

        @ExceptionHandler(AnalisisSentimientoException.class)
        public ResponseEntity<ErrorResponse> handleAnalisisSentimiento(AnalisisSentimientoException ex,
                        HttpServletRequest request) {
                logService.registrarError(ex, request, "ANALISIS_SENTIMIENTO");
                return ResponseEntity.badRequest()
                                .body(new ErrorResponse(
                                                ex.getMessage(),
                                                ErrorCode.BUSINESS_RULE_VIOLATION,
                                                java.time.Instant.now(),
                                                java.util.Map.of("entity", "analisis_sentimiento")));
        }

        @ExceptionHandler(OptimTurnosException.class)
        public ResponseEntity<ErrorResponse> handleOptimTurnos(OptimTurnosException ex, HttpServletRequest request) {
                logService.registrarError(ex, request, "OPTIM_TURNOS");
                return ResponseEntity.badRequest()
                                .body(new ErrorResponse(
                                                ex.getMessage(),
                                                ErrorCode.BUSINESS_RULE_VIOLATION,
                                                java.time.Instant.now(),
                                                java.util.Map.of("entity", "optim_turnos")));
        }

        @ExceptionHandler(CapacitacionException.class)
        public ResponseEntity<ErrorResponse> handleCapacitacion(CapacitacionException ex, HttpServletRequest request) {
                logService.registrarError(ex, request, "CAPACITACION");
                return ResponseEntity.badRequest()
                                .body(new ErrorResponse(
                                                ex.getMessage(),
                                                ErrorCode.BUSINESS_RULE_VIOLATION,
                                                java.time.Instant.now(),
                                                java.util.Map.of("entity", "capacitacion")));
        }

        @ExceptionHandler(OkrException.class)
        public ResponseEntity<ErrorResponse> handleOkr(OkrException ex, HttpServletRequest request) {
                logService.registrarError(ex, request, "DOCUMENTO");
                return ResponseEntity.badRequest().body(new ErrorResponse(
                                ex.getMessage(),
                                ErrorCode.BUSINESS_RULE_VIOLATION,
                                java.time.Instant.now(),
                                java.util.Map.of("entity", "okr")));
        }

        @ExceptionHandler(DocumentoException.class)
        public ResponseEntity<ErrorResponse> handleDocumento(DocumentoException ex, HttpServletRequest request) {
                logService.registrarError(ex, request, "DOCUMENTO");
                return ResponseEntity.badRequest().body(new ErrorResponse(
                                ex.getMessage(),
                                ErrorCode.BUSINESS_RULE_VIOLATION,
                                java.time.Instant.now(),
                                java.util.Map.of("entity", "documento")));
        }

        @ExceptionHandler(RateLimitExceededException.class)
        public ResponseEntity<ErrorResponse> handleRateLimitExceeded(RateLimitExceededException ex,
                        HttpServletRequest request) {
                logService.registrarError(ex, request, "Rate limit excedido: " + ex.getLimitType());
                if (alertingService != null) {
                        alertingService.enviarAlertaFalloNotificacion(null, "RATE_LIMIT", ex.getMessage(), null);
                }
                Map<String, String> details = Map.of(
                                "limitType", ex.getLimitType(),
                                "remainingRequests", String.valueOf(Math.max(0, ex.getRemainingRequests())));
                return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                                .header("Retry-After", "3600")
                                .header("X-RateLimit-Remaining", String.valueOf(Math.max(0, ex.getRemainingRequests())))
                                .body(new ErrorResponse("Límite de solicitudes excedido. Intente nuevamente más tarde.",
                                                ErrorCode.TOO_MANY_REQUESTS, Instant.now(), details));
        }

        @ExceptionHandler(NotificacionException.class)
        public ResponseEntity<ErrorResponse> handleNotificacionException(NotificacionException ex,
                        HttpServletRequest request) {
                logService.registrarError(ex, request, "NOTIFICACION ERROR: " + ex.getMessage());
                if (alertingService != null) {
                        alertingService.enviarAlertaFalloNotificacion(null, "VALIDATION", ex.getMessage(), null);
                }
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                                .body(new ErrorResponse(
                                                "Error en la solicitud de notificación. Verifique los datos enviados.",
                                                ErrorCode.BAD_REQUEST, Instant.now(), Map.of()));
        }

        @ExceptionHandler(org.example.apprrhh.contrato.infrastructure.ContratoException.class)
        public ResponseEntity<ErrorResponse> handleContratoException(
                        org.example.apprrhh.contrato.infrastructure.ContratoException ex, HttpServletRequest request) {
                logService.registrarError(ex, request, "CONTRATO");
                return ResponseEntity.badRequest()
                                .body(new ErrorResponse(
                                                ex.getMessage(),
                                                ErrorCode.BUSINESS_RULE_VIOLATION,
                                                Instant.now(),
                                                Map.of("entity", "contrato")));
        }
}
