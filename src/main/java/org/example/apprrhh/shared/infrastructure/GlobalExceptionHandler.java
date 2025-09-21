package org.example.apprrhh.shared.infrastructure;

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
import org.example.apprrhh.okr.infrastructure.OkrException;
import org.example.apprrhh.optimTurnos.infrastructure.OptimTurnosException;
import org.example.apprrhh.permisoEspecial.infrastructure.PermisoEspecialException;
import org.example.apprrhh.procesoSeleccion.infrastructure.ProcesoSeleccionException;
import org.example.apprrhh.puesto.infrastructure.PuestoBusinessException;
import org.example.apprrhh.reglasHorasExtra.infrastructure.ReglaHorasExtraBusinessException;
import org.example.apprrhh.saldoVacaciones.infrastructure.SaldoVacacionesException;
import org.example.apprrhh.sucursal.infrastructure.SucursalBusinessException;
import org.springframework.context.support.DefaultMessageSourceResolvable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.InternalAuthenticationServiceException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.nio.file.AccessDeniedException;
import java.time.Instant;

import java.util.Map;


@RestControllerAdvice
public class GlobalExceptionHandler {

    public record ErrorResponse(String message, ErrorCode code, Instant timestamp, Map<String, String> details) {
    }
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException ex){
        var details = ex.getBindingResult().getFieldErrors().stream()
                .collect(java.util.stream.Collectors.toMap(FieldError::getField, DefaultMessageSourceResolvable::getDefaultMessage, (a, b)->a));
        return ResponseEntity.badRequest().body(new ErrorResponse("Validación fallida", ErrorCode.VALIDATION, Instant.now(), details));
    }

    @ExceptionHandler({BadCredentialsException.class})
    public ResponseEntity<ErrorResponse> handleBadCred(BadCredentialsException ex){
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(new ErrorResponse("Credenciales inválidas", ErrorCode.UNAUTHORIZED, Instant.now(), Map.of()));
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErrorResponse> handleDenied(AccessDeniedException ex){
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(new ErrorResponse("Acceso denegado", ErrorCode.FORBIDDEN, Instant.now(), Map.of()));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse> handleIllegalArg(IllegalArgumentException ex){
        return ResponseEntity.badRequest()
                .body(new ErrorResponse(ex.getMessage(), ErrorCode.VALIDATION, Instant.now(), Map.of()));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGeneric(Exception ex){
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ErrorResponse("Error interno", ErrorCode.INTERNAL, Instant.now(), Map.of("cause", ex.getClass().getSimpleName())));
    }
    @ExceptionHandler(DeduccionBusinessException.class)
    public ResponseEntity<ErrorResponse> handleDeduccionBusinessException(DeduccionBusinessException ex) {
        return ResponseEntity.badRequest()
                .body(new ErrorResponse(
                        ex.getMessage(),
                        ErrorCode.BUSINESS_RULE_VIOLATION,
                        Instant.now(),
                        Map.of("entity", "deduccion")
                ));
    }
    @ExceptionHandler(PuestoBusinessException.class)
    public ResponseEntity<ErrorResponse> handlePuestoBusinessException(PuestoBusinessException ex) {
        return ResponseEntity.badRequest()
                .body(new ErrorResponse(
                        ex.getMessage(),
                        ErrorCode.BUSINESS_RULE_VIOLATION,
                        Instant.now(),
                        Map.of("entity", "puesto")
                ));
    }
    @ExceptionHandler(SucursalBusinessException.class)
    public ResponseEntity<ErrorResponse> handleSucursalBusinessException(SucursalBusinessException ex) {
        return ResponseEntity.badRequest()
                .body(new ErrorResponse(
                        ex.getMessage(),
                        ErrorCode.BUSINESS_RULE_VIOLATION,
                        Instant.now(),
                        Map.of("entity", "sucursal")
                ));
    }
    @ExceptionHandler(BeneficioBusinessException.class)
    public ResponseEntity<ErrorResponse> handleBeneficioBusinessException(BeneficioBusinessException ex) {
        return ResponseEntity.badRequest()
                .body(new ErrorResponse(
                        ex.getMessage(),
                        ErrorCode.BUSINESS_RULE_VIOLATION,
                        Instant.now(),
                        Map.of("entity", "beneficio")
                ));
    }
    @ExceptionHandler(CandidatoBusinessException.class)
    public ResponseEntity<ErrorResponse> handleCandidatoBusinessException(CandidatoBusinessException ex) {
        return ResponseEntity.badRequest()
                .body(new ErrorResponse(
                        ex.getMessage(),
                        ErrorCode.BUSINESS_RULE_VIOLATION,
                        Instant.now(),
                        Map.of("entity", "candidato")
                ));
    }
    @ExceptionHandler(CalendarioLaboralException.class)
    public ResponseEntity<?> handleCalendarioException(CalendarioLaboralException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of(
                "message", ex.getMessage(),
                "code", "CALENDARIO_ERROR",
                "timestamp", java.time.Instant.now()
        ));
    }
    @ExceptionHandler(ReglaHorasExtraBusinessException.class)
    public ResponseEntity<ErrorResponse> handleReglaHorasExtraBusinessException(ReglaHorasExtraBusinessException ex) {
        return ResponseEntity.badRequest()
                .body(new ErrorResponse(
                        ex.getMessage(),
                        ErrorCode.BUSINESS_RULE_VIOLATION,
                        Instant.now(),
                        Map.of("entity", "regla_horas_extra")
                ));
    }
    @ExceptionHandler(FlujoAprobacionException.class)
    public ResponseEntity<Map<String, Object>> handleFlujoAprobacion(FlujoAprobacionException ex) {
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(Map.of(
                        "message", ex.getMessage(),
                        "code", "FLUJO_APROBACION_ERROR",
                        "timestamp", Instant.now().toString()
                ));
    }
    @ExceptionHandler(ProcesoSeleccionException.class)
    public ResponseEntity<ErrorResponse> handleProcesoSeleccionBusinessException(ProcesoSeleccionException ex) {
        return ResponseEntity.badRequest()
                .body(new ErrorResponse(
                        ex.getMessage(),
                        ErrorCode.BUSINESS_RULE_VIOLATION,
                        Instant.now(),
                        Map.of("entity", "proceso_seleccion")
                ));
    }
    @ExceptionHandler(EntrevistaException.class)
    public ResponseEntity<ErrorResponse> handleEntrevistaBusinessException(EntrevistaException ex) {
        return ResponseEntity.badRequest()
                .body(new ErrorResponse(
                        ex.getMessage(),
                        ErrorCode.BUSINESS_RULE_VIOLATION,
                        Instant.now(),
                        Map.of("entity", "entrevista")
                ));
    }
    @ExceptionHandler(CurriculumEmpleadoException.class)
    public ResponseEntity<ErrorResponse> handleCurriculumEmpleadoBusinessException(CurriculumEmpleadoException ex) {
        return ResponseEntity.badRequest()
                .body(new ErrorResponse(
                        ex.getMessage(),
                        ErrorCode.BUSINESS_RULE_VIOLATION,
                        Instant.now(),
                        Map.of("entity", "curriculum_empleado")
                ));
    }
    @ExceptionHandler(CurriculumEmpleadoEmbeddingException.class)
    public ResponseEntity<ErrorResponse> handleCurriculumEmpleadoEmbedding(CurriculumEmpleadoEmbeddingException ex) {
        return ResponseEntity.badRequest()
                .body(new ErrorResponse(
                        ex.getMessage(),
                        ErrorCode.BUSINESS_RULE_VIOLATION,
                        Instant.now(),
                        Map.of("entity", "curriculum_empleado_embedding")
                ));
    }
    @ExceptionHandler(HorarioEmpleadoException.class)
    public ResponseEntity<ErrorResponse> handleHorarioEmpleado(HorarioEmpleadoException ex) {
        return ResponseEntity.badRequest()
                .body(new ErrorResponse(
                        ex.getMessage(),
                        ErrorCode.BUSINESS_RULE_VIOLATION,
                        Instant.now(),
                        Map.of("entity", "horario_empleado")
                ));
    }
    @ExceptionHandler(ExcepcionHorarioException.class)
    public ResponseEntity<ErrorResponse> handleExcepcionHorario(ExcepcionHorarioException ex) {
        return ResponseEntity.badRequest()
                .body(new ErrorResponse(
                        ex.getMessage(),
                        ErrorCode.BUSINESS_RULE_VIOLATION,
                        Instant.now(),
                        Map.of("entity", "excepcion_horario")
                ));
    }
    @ExceptionHandler(PermisoEspecialException.class)
    public ResponseEntity<ErrorResponse> handlePermisoEspecialBusinessException(PermisoEspecialException ex) {
        return ResponseEntity.badRequest()
                .body(new ErrorResponse(
                        ex.getMessage(),
                        ErrorCode.BUSINESS_RULE_VIOLATION,
                        Instant.now(),
                        Map.of("entity", "permiso_especial")
                ));
    }
    @ExceptionHandler(MarcacionBusinessException.class)
    public ResponseEntity<ErrorResponse> handleMarcacionBusinessException(MarcacionBusinessException ex) {
        return ResponseEntity.badRequest()
                .body(new ErrorResponse(
                        ex.getMessage(),
                        ErrorCode.BUSINESS_RULE_VIOLATION,
                        Instant.now(),
                        Map.of("entity", "marcacion")
                ));
    }
    @ExceptionHandler(JornadaDiariaBusinessException.class)
    public ResponseEntity<ErrorResponse> handleJornadaDiariaBusinessException(JornadaDiariaBusinessException ex) {
        return ResponseEntity.badRequest()
                .body(new ErrorResponse(
                        ex.getMessage(),
                        ErrorCode.BUSINESS_RULE_VIOLATION,
                        Instant.now(),
                        Map.of("entity", "jornada_diaria")
                ));
    }
    @ExceptionHandler(JustificacionBusinessException.class)
    public ResponseEntity<ErrorResponse> handleJustificacionBusinessException(JustificacionBusinessException ex) {
        return ResponseEntity.badRequest()
                .body(new ErrorResponse(
                        ex.getMessage(),
                        ErrorCode.BUSINESS_RULE_VIOLATION,
                        Instant.now(),
                        Map.of("entity", "justificacion")
                ));
    }
    @ExceptionHandler(LiquidacionAsistenciaException.class)
    public ResponseEntity<ErrorResponse> handleLiquidacionAsistenciaException(LiquidacionAsistenciaException ex) {
        return ResponseEntity.badRequest()
                .body(new ErrorResponse(
                        ex.getMessage(),
                        ErrorCode.BUSINESS_RULE_VIOLATION,
                        Instant.now(),
                        Map.of("entity", "liquidacion_asistencia")
                ));
    }
    @ExceptionHandler(SaldoVacacionesException.class)
    public ResponseEntity<ErrorResponse> handleSaldoVacacionesException(SaldoVacacionesException ex) {
        return ResponseEntity.badRequest()
                .body(new ErrorResponse(
                        ex.getMessage(),
                        ErrorCode.BUSINESS_RULE_VIOLATION,
                        Instant.now(),
                        Map.of("entity", "saldo_vacaciones")
                ));
    }
    @ExceptionHandler(MovVacacionalException.class)
    public ResponseEntity<ErrorResponse> handleMovVacacional(MovVacacionalException ex) {
        return ResponseEntity.badRequest()
                .body(new ErrorResponse(
                        ex.getMessage(),
                        ErrorCode.BUSINESS_RULE_VIOLATION,
                        Instant.now(),
                        Map.of("entity", "mov_vacacional")
                ));
    }
    @ExceptionHandler(AsientoContableException.class)
    public ResponseEntity<GlobalExceptionHandler.ErrorResponse> handleAsientoContable(AsientoContableException ex) {
        return ResponseEntity.badRequest().body(
                new ErrorResponse(
                        ex.getMessage(),
                        ErrorCode.BUSINESS_RULE_VIOLATION,
                        java.time.Instant.now(),
                        java.util.Map.of("entity", "asiento_contable")
                )
        );
    }
    @ExceptionHandler(HistorialAntiguedadEmpException.class)
    public ResponseEntity<GlobalExceptionHandler.ErrorResponse> handleHistAntig(HistorialAntiguedadEmpException ex) {
        return ResponseEntity.badRequest()
                .body(new GlobalExceptionHandler.ErrorResponse(
                        ex.getMessage(),
                        ErrorCode.BUSINESS_RULE_VIOLATION,
                        java.time.Instant.now(),
                        java.util.Map.of("entity", "historial_antiguedad_emp")
                ));
    }
    @ExceptionHandler(IngresoEmpleadoException.class)
    public ResponseEntity<ErrorResponse> handleIngresoEmpleado(IngresoEmpleadoException ex) {
        return ResponseEntity.badRequest()
                .body(new ErrorResponse(
                        ex.getMessage(),
                        ErrorCode.BUSINESS_RULE_VIOLATION,
                        java.time.Instant.now(),
                        java.util.Map.of("entity", "ingreso_empleado")
                ));
    }
    @ExceptionHandler(AnalisisSentimientoException.class)
    public ResponseEntity<ErrorResponse> handleAnalisisSentimiento(AnalisisSentimientoException ex) {
        return ResponseEntity.badRequest()
                .body(new ErrorResponse(
                        ex.getMessage(),
                        ErrorCode.BUSINESS_RULE_VIOLATION,
                        java.time.Instant.now(),
                        java.util.Map.of("entity", "analisis_sentimiento")
                ));
    }
    @ExceptionHandler(OptimTurnosException.class)
    public ResponseEntity<ErrorResponse> handleOptimTurnos(OptimTurnosException ex) {
        return ResponseEntity.badRequest()
                .body(new ErrorResponse(
                        ex.getMessage(),
                        ErrorCode.BUSINESS_RULE_VIOLATION,
                        java.time.Instant.now(),
                        java.util.Map.of("entity", "optim_turnos")
                ));
    }
    @ExceptionHandler(CapacitacionException.class)
    public ResponseEntity<ErrorResponse> handleCapacitacion(CapacitacionException ex) {
        return ResponseEntity.badRequest()
                .body(new ErrorResponse(
                        ex.getMessage(),
                        ErrorCode.BUSINESS_RULE_VIOLATION,
                        java.time.Instant.now(),
                        java.util.Map.of("entity", "capacitacion")
                ));
    }
    @ExceptionHandler(OkrException.class)
    public ResponseEntity<ErrorResponse> handleOkr(OkrException ex) {
        return ResponseEntity.badRequest().body(new ErrorResponse(
                ex.getMessage(),
                ErrorCode.BUSINESS_RULE_VIOLATION,
                java.time.Instant.now(),
                java.util.Map.of("entity", "okr")
        ));
    }
    @ExceptionHandler(DocumentoException.class)
    public ResponseEntity<ErrorResponse> handleDocumento(DocumentoException ex) {
        return ResponseEntity.badRequest().body(new ErrorResponse(
                ex.getMessage(),
                ErrorCode.BUSINESS_RULE_VIOLATION,
                java.time.Instant.now(),
                java.util.Map.of("entity", "documento")
        ));
    }
}
