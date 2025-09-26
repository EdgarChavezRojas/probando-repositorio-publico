package org.example.apprrhh.shared.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("API RRHH - Sistema de Recursos Humanos")
                        .version("1.0.0")
                        .description("API completa del sistema de gestión de recursos humanos")
                        .license(new License().name("MIT License").url("https://opensource.org/licenses/MIT")));
    }

    // 1. Módulo Organización
    @Bean
    public GroupedOpenApi organizacionApi() {
        return GroupedOpenApi.builder()
                .group("01-organizacion")
                .displayName("Organización")
                .pathsToMatch(
                        "/api/sucursales/**",
                        "/api/departamentos/**",
                        "/api/puestos/**"
                )
                .packagesToScan(
                        "org.example.apprrhh.sucursal.adapters.in",
                        "org.example.apprrhh.departamento.adapters.in",
                        "org.example.apprrhh.puesto.adapters.in"
                )
                .build();
    }

    // 2. Módulo Personal
    @Bean
    public GroupedOpenApi personalApi() {
        return GroupedOpenApi.builder()
                .group("02-personal")
                .displayName("Personal")
                .pathsToMatch(
                        "/api/empleados/**",
                        "/api/contratos/**",
                        "/api/tipo-contratos/**",
                        "/api/beneficios/**",
                        "/api/empleado-beneficio/**",
                        "/api/dependientes/**",
                        "/api/tipo-dependientes/**",
                        "/api/empleado-grupo/**",
                        "/api/historial-antiguedad/**",
                        "/api/parametro-antiguedad/**"
                )
                .packagesToScan(
                        "org.example.apprrhh.empleado.adapters.in",
                        "org.example.apprrhh.contrato.adapters.in",
                        "org.example.apprrhh.tipoContrato.adapters.in",
                        "org.example.apprrhh.beneficio.adapters.in",
                        "org.example.apprrhh.empleadoBeneficio.adapters.in",
                        "org.example.apprrhh.dependiente.adapters.in",
                        "org.example.apprrhh.tipoDependiente.adapters.in",
                        "org.example.apprrhh.empleadoGrupo.adapters.in",
                        "org.example.apprrhh.historialAntiguedadEmp.adapters.in",
                        "org.example.apprrhh.parametroAntiguedad.adapters.in"
                )
                .build();
    }

    // 3. Módulo Asistencia
    @Bean
    public GroupedOpenApi asistenciaApi() {
        return GroupedOpenApi.builder()
                .group("03-asistencia")
                .displayName("Asistencia")
                .pathsToMatch(
                        "/api/calendarios/**",
                        "/api/reglas-asistencia/**",
                        "/api/reglas-horas-extra/**",
                        "/api/horarios/**",
                        "/api/marcaciones/**",
                        "/api/justificaciones/**",
                        "/api/excepciones-horario/**",
                        "/api/liquidaciones/**",
                        "/api/liquidacion-detalle/**",
                        "/api/permisos-especiales/**",
                        "/api/jornadas/**",
                        "/api/feriados/**"
                )
                .packagesToScan(
                        "org.example.apprrhh.calendarioLaboral.adapters.in",
                        "org.example.apprrhh.reglaAsistencia.adapters.in",
                        "org.example.apprrhh.reglasHorasExtra.adapters.in",
                        "org.example.apprrhh.horarioEmpleado.adapters.in",
                        "org.example.apprrhh.marcacion.adapters.in",
                        "org.example.apprrhh.justificacion.adapters.in",
                        "org.example.apprrhh.excepcionHorario.adapters.in",
                        "org.example.apprrhh.liquidacionAsistencia.adapters.in",
                        "org.example.apprrhh.liquidacionAsistenciaDetalle.adapters.in",
                        "org.example.apprrhh.permisoEspecial.adapters.in",
                        "org.example.apprrhh.jornadaDiaria.adapters.in",
                        "org.example.apprrhh.feriado.adapters.in"
                )
                .build();
    }

    // 4. Módulo Vacaciones
    @Bean
    public GroupedOpenApi vacacionesApi() {
        return GroupedOpenApi.builder()
                .group("04-vacaciones")
                .displayName("Vacaciones")
                .pathsToMatch(
                        "/api/politica-vacaciones/**",
                        "/api/saldo-vacaciones/**",
                        "/api/mov-vacacional/**",
                        "/api/solicitud-vacaciones/**",
                        "/api/salida-empleado/**"
                )
                .packagesToScan(
                        "org.example.apprrhh.politicaVacaciones.adapters.in",
                        "org.example.apprrhh.saldoVacaciones.adapters.in",
                        "org.example.apprrhh.movVacacional.adapters.in",
                        "org.example.apprrhh.solicitudVacaciones.adapters.in",
                        "org.example.apprrhh.salidaEmpleado.adapters.in"
                )
                .build();
    }

    // 5. Módulo Planillas
    @Bean
    public GroupedOpenApi planillasApi() {
        return GroupedOpenApi.builder()
                .group("05-planillas")
                .displayName("Planillas")
                .pathsToMatch(
                        "/api/grupo-planilla/**",
                        "/api/tipo-pago/**",
                        "/api/nomina/**",
                        "/api/nomina-aprobacion/**",
                        "/api/boleta-pago/**",
                        "/api/boleta-ingreso/**",
                        "/api/boleta-egreso/**",
                        "/api/boleta-deduccion/**",
                        "/api/plantilla-boleta/**",
                        "/api/plantilla-planilla/**",
                        "/api/pago-personal/**",
                        "/api/anticipo-sueldo/**"
                )
                .packagesToScan(
                        "org.example.apprrhh.grupoPlanilla.adapters.in",
                        "org.example.apprrhh.TipoPago.adapters.in",
                        "org.example.apprrhh.nomina.adapters.in",
                        "org.example.apprrhh.nominaAprobacion.adapters.in",
                        "org.example.apprrhh.boletaPago.adapters.in",
                        "org.example.apprrhh.boletaIngreso.adapters.in",
                        "org.example.apprrhh.boletaEgreso.adapters.in",
                        "org.example.apprrhh.boletaDeduccion.adapters.in",
                        "org.example.apprrhh.plantillaBoleta.adapters.in",
                        "org.example.apprrhh.plantillaPlanilla.adapters.in",
                        "org.example.apprrhh.pagoPersonal.adapters.in",
                        "org.example.apprrhh.anticipoSueldo.adapters.in"
                )
                .build();
    }

    // 6. Módulo Reclutamiento
    @Bean
    public GroupedOpenApi reclutamientoApi() {
        return GroupedOpenApi.builder()
                .group("06-reclutamiento")
                .displayName("Reclutamiento")
                .pathsToMatch(
                        "/api/vacante/**",
                        "/api/candidato/**",
                        "/api/proceso-seleccion/**",
                        "/api/entrevista/**",
                        "/api/curriculum-empleado/**",
                        "/api/cv/**",
                        "/api/job-description/**"
                )
                .packagesToScan(
                        "org.example.apprrhh.vacante.adapters.in",
                        "org.example.apprrhh.candidato.adapters.in",
                        "org.example.apprrhh.procesoSeleccion.adapters.in",
                        "org.example.apprrhh.entrevista.adapters.in",
                        "org.example.apprrhh.curriculumEmpleado.adapters.in",
                        "org.example.apprrhh.cv.adapters.in",
                        "org.example.apprrhh.jobDescription.adapters.in"
                )
                .build();
    }

    // 7. Módulo Capacitación
    @Bean
    public GroupedOpenApi capacitacionApi() {
        return GroupedOpenApi.builder()
                .group("07-capacitacion")
                .displayName("Capacitación")
                .pathsToMatch(
                        "/api/cursos/**",
                        "/api/recomendaciones/**",
                        "/api/capacitacion/**",
                        "/api/evaluacion-desempeno/**",
                        "/api/okr/**"
                )
                .packagesToScan(
                        "org.example.apprrhh.curso.adapters.in",
                        "org.example.apprrhh.recomendacionCurso.adapters.in",
                        "org.example.apprrhh.capacitacion.adapters.in",
                        "org.example.apprrhh.evaluacionDesempeno.adapters.in",
                        "org.example.apprrhh.okr.adapters.in"
                )
                .build();
    }

    // 8. Módulo Flujos
    @Bean
    public GroupedOpenApi flujosApi() {
        return GroupedOpenApi.builder()
                .group("08-flujos")
                .displayName("Flujos")
                .pathsToMatch(
                        "/api/flujo-aprobacion/**",
                        "/api/paso-flujo/**"
                )
                .packagesToScan(
                        "org.example.apprrhh.flujoAprobacion.adapters.in",
                        "org.example.apprrhh.pasoFlujo.adapters.in"
                )
                .build();
    }

    // 9. Módulo Contabilidad
    @Bean
    public GroupedOpenApi contabilidadApi() {
        return GroupedOpenApi.builder()
                .group("09-contabilidad")
                .displayName("Contabilidad")
                .pathsToMatch(
                        "/api/comprobante-contable/**",
                        "/api/asiento-contable/**",
                        "/api/deduccion/**",
                        "/api/egreso-empleado/**",
                        "/api/tipo-egreso/**",
                        "/api/ingreso-empleado/**",
                        "/api/tipo-ingreso/**",
                        "/api/tipo-salida/**"
                )
                .packagesToScan(
                        "org.example.apprrhh.comprobanteContable.adapters.in",
                        "org.example.apprrhh.asientoContable.adapters.in",
                        "org.example.apprrhh.Deduccion.adapters.in",
                        "org.example.apprrhh.egresoEmpleado.adapters.in",
                        "org.example.apprrhh.tipoEgreso.adapters.in",
                        "org.example.apprrhh.ingresoEmpleado.adapters.in",
                        "org.example.apprrhh.tipoIngreso.adapters.in",
                        "org.example.apprrhh.tipoSalida.adapters.in"
                )
                .build();
    }

    // 10. Módulo IA / Analítica
    @Bean
    public GroupedOpenApi iaAnaliticaApi() {
        return GroupedOpenApi.builder()
                .group("10-ia-analitica")
                .displayName("IA / Analítica")
                .pathsToMatch(
                        "/api/modelo-ia/**",
                        "/api/features/**",
                        "/api/empleado-feature/**",
                        "/api/prediccion-rotacion/**",
                        "/api/optim-turnos/**",
                        "/api/analisis-sentimiento/**"
                )
                .packagesToScan(
                        "org.example.apprrhh.modeloIA.adapters.in",
                        "org.example.apprrhh.feature.adapters.in",
                        "org.example.apprrhh.empleadoFeature.adapters.in",
                        "org.example.apprrhh.prediccionRotacion.adapters.in",
                        "org.example.apprrhh.optimTurnos.adapters.in",
                        "org.example.apprrhh.analisisSentimiento.adapters.in"
                )
                .build();
    }

    // 11. Módulo Documentos / Comunicaciones
    @Bean
    public GroupedOpenApi documentosComunicacionesApi() {
        return GroupedOpenApi.builder()
                .group("11-docs-comunicaciones")
                .displayName("Documentos / Comunicaciones")
                .pathsToMatch(
                        "/api/documentos/**",
                        "/api/notificaciones/**",
                        "/api/solicitudes/**",
                        "/api/chatbot-log/**"
                )
                .packagesToScan(
                        "org.example.apprrhh.documento.adapters.in",
                        "org.example.apprrhh.notificacion.adapters.in",
                        "org.example.apprrhh.solicitud.adapters.in",
                        "org.example.apprrhh.chatbotLog.adapters.in"
                )
                .build();
    }

    // 12. Módulo Otros
    @Bean
    public GroupedOpenApi otrosApi() {
        return GroupedOpenApi.builder()
                .group("12-otros")
                .displayName("Otros")
                .pathsToMatch(
                        "/api/log-sistema/**",
                        "/api/auth/**"
                )
                .packagesToScan(
                        "org.example.apprrhh.LogSistema.adapters.in",
                        "org.example.apprrhh.auth.adapters.in"
                )
                .build();
    }
}
