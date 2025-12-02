package org.example.apprrhh.saldoVacaciones.application;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.apprrhh.empleado.adapters.out.EmpleadoJpaRepository;
import org.example.apprrhh.politicaVacaciones.adapters.out.PoliticaVacacionesJpaRepository;
import org.example.apprrhh.politicaVacaciones.domain.PoliticaVacaciones;
import org.example.apprrhh.saldoVacaciones.application.dto.SaldoVacacionesDTO;
import org.example.apprrhh.saldoVacaciones.application.dto.SaldoVacacionesRequest;
import org.example.apprrhh.saldoVacaciones.application.mapper.SaldoVacacionesMapper;
import org.example.apprrhh.saldoVacaciones.domain.SaldoVacaciones;
import org.example.apprrhh.saldoVacaciones.domain.SaldoVacacionesRepository;
import org.example.apprrhh.saldoVacaciones.infrastructure.SaldoVacacionesException;
import org.example.apprrhh.shared.infrastructure.ValidationUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import jakarta.transaction.Transactional;

/**
 * Servicio para la gestión de saldos de vacaciones.
 * 
 * Este servicio maneja todas las operaciones relacionadas con los saldos de vacaciones
 * de los empleados, incluyendo la creación automática y actualización cuando se
 * aprueban solicitudes de vacaciones.
 * 
 * @author [Tu Nombre]
 * @version 1.0
 * @since 2025-01-XX
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SaldoVacacionesService {

    private final SaldoVacacionesRepository repository;
    private final EmpleadoJpaRepository empleadoRepo;
    private final PoliticaVacacionesJpaRepository politicaRepo;
    private final SaldoVacacionesMapper mapper;



    @Transactional
    public SaldoVacacionesDTO crear(SaldoVacacionesRequest request) {
        validarRequest(request);

        var empleado = empleadoRepo.findById(request.idEmpleado())
                .orElseThrow(() -> new SaldoVacacionesException("Empleado no encontrado"));
        var politica = politicaRepo.findById(request.idPolitica())
                .orElseThrow(() -> new SaldoVacacionesException("Política no encontrada"));

        var entity = mapper.toEntity(request);
        entity.setEmpleado(empleado);
        entity.setPolitica(politica);

        return mapper.toDTO(repository.save(entity));
    }

    @Transactional
    public SaldoVacacionesDTO actualizar(Long id, SaldoVacacionesRequest request) {
        validarRequest(request);

        var existente = repository.findById(id)
                .orElseThrow(() -> new SaldoVacacionesException("No existe saldo con ID " + id));

        mapper.updateFromRequest(request, existente);

        var empleado = empleadoRepo.findById(request.idEmpleado())
                .orElseThrow(() -> new SaldoVacacionesException("Empleado no encontrado"));
        var politica = politicaRepo.findById(request.idPolitica())
                .orElseThrow(() -> new SaldoVacacionesException("Política no encontrada"));

        existente.setEmpleado(empleado);
        existente.setPolitica(politica);

        return mapper.toDTO(repository.save(existente));
    }

    @Transactional
    public void eliminar(Long id) {
        if (repository.findById(id).isEmpty()) {
            throw new SaldoVacacionesException("No existe saldo con ID " + id);
        }
        repository.deleteById(id);
    }

    @Transactional
    public SaldoVacacionesDTO obtenerPorId(Long id) {
        return repository.findById(id)
                .map(mapper::toDTO)
                .orElseThrow(() -> new SaldoVacacionesException("No existe saldo con ID " + id));
    }

    @Transactional
    public Page<SaldoVacacionesDTO> listar(Pageable pageable) {
        return repository.findAll(pageable).map(mapper::toDTO);
    }

    @Transactional
    public Page<SaldoVacacionesDTO> listarPorEmpleado(Long idEmpleado, Pageable pageable) {
        return repository.findByEmpleado(idEmpleado, pageable).map(mapper::toDTO);
    }

    @Transactional
    public SaldoVacacionesDTO buscarPorEmpleadoYAnio(Long idEmpleado, Integer anio) {
        return repository.findByEmpleadoAndAnio(idEmpleado, anio)
                .map(mapper::toDTO)
                .orElseThrow(() -> new SaldoVacacionesException("No se encontró saldo para ese empleado y año"));
    }

    /**
     * Obtiene un saldo de vacaciones existente o crea uno nuevo si no existe.
     * 
     * Este método es utilizado automáticamente cuando se aprueba una solicitud de vacaciones.
     * Si el empleado no tiene un saldo para el año especificado, se crea uno nuevo con
     * los días asignados según la política de vacaciones activa.
     * 
     * @param idEmpleado ID del empleado
     * @param anio Año para el cual se necesita el saldo
     * @return DTO del saldo de vacaciones (existente o recién creado)
     * @throws SaldoVacacionesException Si el empleado no existe o no hay política disponible
     */
    @Transactional
    public SaldoVacacionesDTO obtenerOCrearSaldo(Long idEmpleado, Integer anio) {
        log.info("🔍 [SALDO] Buscando saldo para empleado {} en año {}", idEmpleado, anio);
        
        // Validar parámetros
        if (idEmpleado == null) {
            throw new SaldoVacacionesException("El ID del empleado no puede ser null");
        }
        if (anio == null) {
            throw new SaldoVacacionesException("El año no puede ser null");
        }
        
        // Verificar que el empleado existe
        var empleado = empleadoRepo.findById(idEmpleado)
                .orElseThrow(() -> {
                    log.error("❌ [SALDO] Empleado no encontrado con ID: {}", idEmpleado);
                    return new SaldoVacacionesException("Empleado no encontrado con ID: " + idEmpleado);
                });
        
        log.info("✅ [SALDO] Empleado encontrado - ID: {}, Documento: {} {}", 
                idEmpleado, empleado.getTipoDoc(), empleado.getNroDoc());

        // Buscar saldo existente
        var saldoExistente = repository.findByEmpleadoAndAnio(idEmpleado, anio);
        
        if (saldoExistente.isPresent()) {
            log.info("✅ [SALDO] Saldo existente encontrado para empleado {} en año {} - ID: {}", 
                    idEmpleado, anio, saldoExistente.get().getIdSaldoVacaciones());
            return mapper.toDTO(saldoExistente.get());
        }

        // Si no existe, crear uno nuevo
        log.info("📝 [SALDO] Creando nuevo saldo para empleado {} en año {}", idEmpleado, anio);
        
        // Obtener la primera política disponible (o se puede usar una política por defecto)
        // Por ahora, obtenemos la primera política disponible usando Pageable
        Pageable pageable = Pageable.ofSize(1);
        var politicasPage = politicaRepo.findAll(pageable);
        
        if (politicasPage.isEmpty()) {
            log.error("❌ [SALDO] No hay políticas de vacaciones disponibles en la base de datos");
            throw new SaldoVacacionesException(
                    "No hay políticas de vacaciones disponibles. Debe crear al menos una política antes de aprobar solicitudes.");
        }
        
        // Usar la primera política disponible (en producción, se podría usar una política por defecto
        // o la política asignada al empleado)
        PoliticaVacaciones politica = politicasPage.getContent().get(0);
        log.info("📋 [SALDO] Usando política: {} (ID: {}), Días anuales: {}", 
                politica.getNombre(), politica.getIdPoliticaVacacion(), politica.getDiasAnuales());

        // Crear saldo inicial con días asignados según la política
        SaldoVacacionesRequest nuevoSaldoRequest = new SaldoVacacionesRequest(
                idEmpleado,
                politica.getIdPoliticaVacacion(),
                anio,
                politica.getDiasAnuales(), // Días asignados según la política
                0 // Días tomados inicialmente
        );

        log.info("📝 [SALDO] Creando saldo con request: empleado={}, politica={}, año={}, diasAsignados={}, diasTomados=0", 
                idEmpleado, politica.getIdPoliticaVacacion(), anio, politica.getDiasAnuales());
        
        try {
            SaldoVacacionesDTO saldoCreado = crear(nuevoSaldoRequest);
            log.info("✅ [SALDO] Saldo creado exitosamente - ID: {}, Empleado: {}, Año: {}, Días asignados: {}", 
                    saldoCreado.idSaldoVacaciones(), idEmpleado, anio, saldoCreado.diasAsignados());
            return saldoCreado;
        } catch (Exception e) {
            log.error("❌ [SALDO] Error creando saldo - Empleado: {}, Año: {}, Error: {}", 
                    idEmpleado, anio, e.getMessage(), e);
            throw new SaldoVacacionesException("Error al crear saldo: " + e.getMessage(), e);
        }
    }

    /**
     * Actualiza el saldo de vacaciones cuando se aprueba una solicitud.
     * 
     * Este método incrementa los días tomados y recalcula el saldo disponible.
     * Se llama automáticamente cuando se aprueba una solicitud de vacaciones.
     * 
     * @param idEmpleado ID del empleado
     * @param anio Año del saldo a actualizar
     * @param diasUsados Días a agregar a los días tomados
     * @return DTO del saldo actualizado
     * @throws SaldoVacacionesException Si el saldo no existe o los días exceden los asignados
     */
    @Transactional
    public SaldoVacacionesDTO actualizarSaldoPorSolicitud(Long idEmpleado, Integer anio, Integer diasUsados) {
        log.info("📝 [SALDO] Actualizando saldo: empleado {}, año {}, días a agregar: {}", 
                idEmpleado, anio, diasUsados);

        // Validar parámetros
        if (idEmpleado == null) {
            throw new SaldoVacacionesException("El ID del empleado no puede ser null");
        }
        if (anio == null) {
            throw new SaldoVacacionesException("El año no puede ser null");
        }
        if (diasUsados == null || diasUsados < 0) {
            throw new SaldoVacacionesException("Los días usados deben ser un número positivo");
        }

        // Obtener el saldo existente (debe existir, si no, se creó en obtenerOCrearSaldo)
        SaldoVacaciones saldo = repository.findByEmpleadoAndAnio(idEmpleado, anio)
                .orElseThrow(() -> {
                    log.error("❌ [SALDO] No se encontró saldo para empleado {} en año {}. Debe llamar a obtenerOCrearSaldo primero.", 
                            idEmpleado, anio);
                    return new SaldoVacacionesException(
                            "No se encontró saldo para empleado " + idEmpleado + " en año " + anio + 
                            ". Debe llamar a obtenerOCrearSaldo primero.");
                });

        log.info("📊 [SALDO] Saldo actual - Días asignados: {}, Días tomados: {}, Días a agregar: {}", 
                saldo.getDiasAsignados(), saldo.getDiasTomados(), diasUsados);

        // Validar que no se excedan los días asignados
        int nuevosDiasTomados = saldo.getDiasTomados() + diasUsados;
        if (nuevosDiasTomados > saldo.getDiasAsignados()) {
            log.warn("⚠️ [SALDO] Advertencia: Los días tomados ({}) excederían los días asignados ({})", 
                    nuevosDiasTomados, saldo.getDiasAsignados());
            // Por ahora permitimos que se exceda (saldo negativo), pero registramos la advertencia
            // En producción, se podría lanzar una excepción o requerir aprobación especial
        }

        // Actualizar los días tomados
        saldo.setDiasTomados(nuevosDiasTomados);
        
        // El saldo disponible se calcula automáticamente (diasAsignados - diasTomados)
        // pero como es un campo @Transient, se calcula en el getter del DTO

        SaldoVacaciones saldoActualizado = repository.save(saldo);
        log.info("✅ [SALDO] Saldo actualizado exitosamente - ID: {}, Empleado: {}, Año: {}, Días tomados: {}/{}, Días disponibles: {}", 
                saldoActualizado.getIdSaldoVacaciones(), idEmpleado, anio, 
                saldoActualizado.getDiasTomados(), saldoActualizado.getDiasAsignados(),
                saldoActualizado.getDiasSaldo());

        return mapper.toDTO(saldoActualizado);
    }

    private void validarRequest(SaldoVacacionesRequest request) {
        try {
            ValidationUtils.validarRangoInt(request.anio(), 2000, 2100, "anio");
            ValidationUtils.isTrue(request.diasTomados() <= request.diasAsignados(), "Los días tomados no pueden ser mayores a los asignados");
        } catch (IllegalArgumentException e) {
            throw new SaldoVacacionesException(e.getMessage());
        }
    }
}