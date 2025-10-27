package org.example.apprrhh.grupoPlanilla.application;


import lombok.RequiredArgsConstructor;
import org.example.apprrhh.empleado.domain.EmpleadoRepository;
import org.example.apprrhh.empleadoGrupo.domain.EmpleadoGrupo;
import org.example.apprrhh.empleadoGrupo.domain.EmpleadoGrupoId;
import org.example.apprrhh.grupoPlanilla.application.dto.GrupoPlanillaDTO;
import org.example.apprrhh.grupoPlanilla.application.dto.GrupoPlanillaRequest;
import org.example.apprrhh.grupoPlanilla.application.mapper.GrupoPlanillaMapper;
import org.example.apprrhh.grupoPlanilla.domain.GrupoPlanilla;
import org.example.apprrhh.grupoPlanilla.domain.GrupoPlanillaRepository;
import org.example.apprrhh.grupoPlanilla.domain.TipoCiclo;
import org.example.apprrhh.grupoPlanilla.infrastructure.GrupoPlanillaException;
import org.example.apprrhh.sucursal.domain.SucursalRepository;
import org.example.apprrhh.shared.infrastructure.ValidationUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.*;


@Service
@RequiredArgsConstructor
public class GrupoPlanillaService {

    private final GrupoPlanillaRepository grupoRepo;
    private final EmpleadoRepository empleadoRepo;
    private final SucursalRepository sucursalRepo;
    private final GrupoPlanillaMapper mapper;

    private static final String MSG_GRUPO_NO_ENCONTRADO = "Grupo no encontrado";
    private static final String MSG_SUCURSAL_NO_ENCONTRADA = "Sucursal no encontrada";
    private static final String MSG_EMPLEADO_NO_ENCONTRADO = "Empleado no encontrado: %d";
    private static final String MSG_NOMBRE_DUPLICADO = "Ya existe un grupo con ese nombre en la sucursal";
    private static final String MSG_MONEDA_INVALIDA = "Moneda inválida (ISO-4217): %s";


    @Transactional
    public GrupoPlanillaDTO crear(GrupoPlanillaRequest request) {
        ValidationUtils.validarId(request.idSucursal(), "idSucursal");
        ValidationUtils.notBlank(request.nombre(), "El nombre es obligatorio");
        var sucursal = sucursalRepo.findById(request.idSucursal())
                .orElseThrow(() -> new GrupoPlanillaException(MSG_SUCURSAL_NO_ENCONTRADA));
        assertMonedaValida(request.moneda());
        if (request.reglasJson() != null && !request.reglasJson().isBlank()) {
            assertJsonValido(request.reglasJson());
        }
        assertNombreUnico(request.idSucursal(), request.nombre(), null);

        GrupoPlanilla entity = mapper.toEntity(request);
        entity.setSucursal(sucursal);
        // Crear instancias de EmpleadoGrupo usando solo IDs
        List<EmpleadoGrupo> empleadoGrupos = new ArrayList<>();
        if (request.empleadoGrupos() != null) {
            for (Long idEmpleado : request.empleadoGrupos()) {
                var empleado = empleadoRepo.findById(idEmpleado)
                    .orElseThrow(() -> new GrupoPlanillaException(MSG_EMPLEADO_NO_ENCONTRADO.formatted(idEmpleado)));
                EmpleadoGrupo eg = EmpleadoGrupo.builder()
                    .idEmpleadoGrupo(new EmpleadoGrupoId(idEmpleado, null))
                    .empleado(empleado)
                    .grupoPlanilla(entity)
                    .vigenteDesde(LocalDate.now()) // Fecha por defecto
                    .vigenteHasta(null)
                    .build();
                empleadoGrupos.add(eg);
            }
        }
        entity.setEmpleadoGrupos(empleadoGrupos);

        var saved = grupoRepo.save(entity);
        return mapper.toDTO(saved);
    }

    @Transactional
    public GrupoPlanillaDTO actualizar(Long idGrupo, GrupoPlanillaRequest request) {
        ValidationUtils.validarId(request.idSucursal(), "idSucursal");
        ValidationUtils.notBlank(request.nombre(), "El nombre es obligatorio");
        var entity = grupoRepo.findById(idGrupo)
                .orElseThrow(() -> new GrupoPlanillaException(MSG_GRUPO_NO_ENCONTRADO));

        var sucursal = sucursalRepo.findById(request.idSucursal())
                .orElseThrow(() -> new GrupoPlanillaException(MSG_SUCURSAL_NO_ENCONTRADA));

        assertMonedaValida(request.moneda());
        if (request.reglasJson() != null && !request.reglasJson().isBlank()) {
            assertJsonValido(request.reglasJson());
        }
        // si cambiamos sucursal o nombre, validar unicidad
        if (!entity.getNombre().equalsIgnoreCase(request.nombre()) ||
                !Objects.equals(entity.getSucursal().getIdSucursal(), request.idSucursal())) {
            assertNombreUnico(request.idSucursal(), request.nombre(), idGrupo);
        }

        entity.setSucursal(sucursal);
        entity.setNombre(request.nombre());
        entity.setDescripcion(request.descripcion());
        entity.setTipoCiclo(request.tipoCiclo());
        entity.setReglasJson(request.reglasJson());
        entity.setMoneda(request.moneda());
        // Actualizar la lista de EmpleadoGrupo usando solo IDs
        List<EmpleadoGrupo> empleadoGrupos = new ArrayList<>();
        if (request.empleadoGrupos() != null) {
            for (Long idEmpleado : request.empleadoGrupos()) {
                var empleado = empleadoRepo.findById(idEmpleado)
                    .orElseThrow(() -> new GrupoPlanillaException(MSG_EMPLEADO_NO_ENCONTRADO.formatted(idEmpleado)));
                EmpleadoGrupo eg = EmpleadoGrupo.builder()
                    .idEmpleadoGrupo(new EmpleadoGrupoId(idEmpleado, entity.getIdGrupoPlanilla()))
                    .empleado(empleado)
                    .grupoPlanilla(entity)
                    .vigenteDesde(LocalDate.now()) // Fecha por defecto
                    .vigenteHasta(null)
                    .build();
                empleadoGrupos.add(eg);
            }
        }
        entity.setEmpleadoGrupos(empleadoGrupos);

        return mapper.toDTO(grupoRepo.save(entity));
    }

    @Transactional
    public void eliminar(Long idGrupo) {
        if (!grupoRepo.existsById(idGrupo)) {
            throw new GrupoPlanillaException(MSG_GRUPO_NO_ENCONTRADO);
        }
        // Si tu dominio prohíbe borrar con nóminas asociadas, valida aquí (contar en NominaRepo)
        grupoRepo.deleteById(idGrupo);
    }

    @Transactional(readOnly = true)
    public GrupoPlanillaDTO obtener(Long idGrupo) {
        return grupoRepo.findById(idGrupo).map(mapper::toDTO)
                .orElseThrow(() -> new GrupoPlanillaException(MSG_GRUPO_NO_ENCONTRADO));
    }

    @Transactional(readOnly = true)
    public Page<GrupoPlanillaDTO> listar(Pageable pageable) {
        return grupoRepo.findAll(pageable).map(mapper::toDTO);
    }

    /* ============== Consultas/Reglas adicionales ============== */

    @Transactional(readOnly = true)
    public Page<GrupoPlanillaDTO> buscarPorNombre(String nombre, Pageable pageable) {
        return grupoRepo.findByNombreContainingIgnoreCase(nombre, pageable).map(mapper::toDTO);
    }

    @Transactional(readOnly = true)
    public Page<GrupoPlanillaDTO> listarPorSucursal(Long idSucursal, Pageable pageable) {
        return grupoRepo.findBySucursalId(idSucursal, pageable).map(mapper::toDTO);
    }

    @Transactional(readOnly = true)
    public Page<GrupoPlanillaDTO> listarPorCiclo(TipoCiclo tipo, Pageable pageable) {
        return grupoRepo.findByTipoCiclo(tipo, pageable).map(mapper::toDTO);
    }

    /* ============== Gestión de miembros (N:M) ============== */

    @Transactional
    public GrupoPlanillaDTO agregarEmpleados(Long idGrupo, List<Long> empleadosIds) {
        var entity = grupoRepo.findById(idGrupo)
                .orElseThrow(() -> new GrupoPlanillaException(MSG_GRUPO_NO_ENCONTRADO));
        List<EmpleadoGrupo> nuevosGrupos = new ArrayList<>();
        for (Long idEmpleado : empleadosIds) {
            var empleado = empleadoRepo.findById(idEmpleado)
                .orElseThrow(() -> new GrupoPlanillaException(MSG_EMPLEADO_NO_ENCONTRADO.formatted(idEmpleado)));
            EmpleadoGrupo eg = EmpleadoGrupo.builder()
                .idEmpleadoGrupo(new EmpleadoGrupoId(idEmpleado, entity.getIdGrupoPlanilla()))
                .empleado(empleado)
                .grupoPlanilla(entity)
                .vigenteDesde(LocalDate.now())
                .vigenteHasta(null)
                .build();
            nuevosGrupos.add(eg);
        }
        entity.getEmpleadoGrupos().addAll(nuevosGrupos);
        return mapper.toDTO(grupoRepo.save(entity));
    }

    @Transactional
    public GrupoPlanillaDTO quitarEmpleados(Long idGrupo, List<Long> empleadosIds) {
        ValidationUtils.validarId(idGrupo, "idGrupo");
        var entity = grupoRepo.findById(idGrupo)
                .orElseThrow(() -> new GrupoPlanillaException(MSG_GRUPO_NO_ENCONTRADO));
        entity.getEmpleadoGrupos().removeIf(eg -> empleadosIds.contains(eg.getEmpleado().getIdEmpleado()));
        return mapper.toDTO(grupoRepo.save(entity));
    }

    @Transactional(readOnly = true)
    public List<Long> listarEmpleadosIds(Long idGrupo) {
        var entity = grupoRepo.findById(idGrupo)
                .orElseThrow(() -> new GrupoPlanillaException(MSG_GRUPO_NO_ENCONTRADO));
        return entity.getEmpleadoGrupos().stream().map(eg -> eg.getEmpleado().getIdEmpleado()).toList();
    }



    @Transactional
    public Map<String, Object> validarReglas(Long idGrupo) {
        var entity = grupoRepo.findById(idGrupo)
                .orElseThrow(() -> new GrupoPlanillaException(MSG_GRUPO_NO_ENCONTRADO));
        assertJsonValido(entity.getReglasJson());
        return Map.of("idGrupo", idGrupo, "valido", true, "mensaje", "JSON válido");
    }

    @Transactional
    public GrupoPlanillaDTO actualizarReglas(Long idGrupo, String reglasJson) {
        assertJsonValido(reglasJson);
        var entity = grupoRepo.findById(idGrupo)
                .orElseThrow(() -> new GrupoPlanillaException(MSG_GRUPO_NO_ENCONTRADO));
        entity.setReglasJson(reglasJson);
        return mapper.toDTO(grupoRepo.save(entity));
    }
    private void assertMonedaValida(String moneda) {
        try {
            java.util.Currency.getInstance(moneda);
        } catch (Exception e) {
            throw new GrupoPlanillaException(MSG_MONEDA_INVALIDA.formatted(moneda));
        }
    }

    private void assertJsonValido(String contenido) {
        try {
            ValidationUtils.validarJson(contenido, "reglasJson");
        } catch (IllegalArgumentException e) {
            throw new GrupoPlanillaException(e.getMessage());
        }
    }

    private void assertNombreUnico(Long idSucursal, String nombre, Long idGrupoExcluido) {
        boolean exists = grupoRepo.existsNombreBySucursal(idSucursal, nombre);
        if (exists) {
            if (idGrupoExcluido == null) {
                throw new GrupoPlanillaException(MSG_NOMBRE_DUPLICADO);
            }
            // cuando actualizamos: si existe pero es el mismo, OK; si es otro, error
            var encontrados = grupoRepo.findBySucursalId(idSucursal, Pageable.unpaged()).stream()
                    .filter(g -> g.getNombre().equalsIgnoreCase(nombre))
                    .toList();
            if (!encontrados.isEmpty() && !encontrados.getFirst().getIdGrupoPlanilla().equals(idGrupoExcluido)) {
                throw new GrupoPlanillaException(MSG_NOMBRE_DUPLICADO);
            }
        }
    }

}

