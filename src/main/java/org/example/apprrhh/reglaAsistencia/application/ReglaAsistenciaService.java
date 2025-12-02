package org.example.apprrhh.reglaAsistencia.application;

import lombok.RequiredArgsConstructor;
import org.example.apprrhh.reglaAsistencia.application.dto.ReglaAsistenciaDTO;
import org.example.apprrhh.reglaAsistencia.application.dto.ReglaAsistenciaRequest;
import org.example.apprrhh.reglaAsistencia.application.mapper.ReglaAsistenciaMapper;
import org.example.apprrhh.reglaAsistencia.domain.ReglaAsistenciaRepository;
import org.example.apprrhh.reglaAsistencia.domain.ResultadoAsistencia;
import org.example.apprrhh.reglaAsistencia.infrastructure.ReglaAsistenciaException;
import org.example.apprrhh.shared.infrastructure.ValidationUtils;
import org.jetbrains.annotations.Nullable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import org.springframework.transaction.annotation.Transactional;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;

@Service
@RequiredArgsConstructor
public class ReglaAsistenciaService {

    private final ReglaAsistenciaRepository repository;
    private final ReglaAsistenciaMapper mapper;

    private static final String MSG_REGLA_NO_ENCONTRADA = "Regla no encontrada";
    private static final String MSG_TOLERANCIA_NEGATIVA = "La tolerancia no puede ser negativa";
    private static final String MSG_NO_EXISTE_REGLA = "No existe la regla con id ";
    private static final String MSG_TOLERANCIA_MIN_NEG = "La tolerancia mínima no puede ser negativa";
    private static final String MSG_FALTA_FORMULA = "Debe especificar la fórmula de falta";
    private static final String MSG_TARDANZA_FORMULA = "Debe especificar la fórmula de tardanza";

    @Transactional
    public ReglaAsistenciaDTO create(ReglaAsistenciaRequest request) {
        validarRegla(request);
        if (request.toleranciaMin() < 0) {
            throw new IllegalArgumentException(MSG_TOLERANCIA_NEGATIVA);
        }
        String descTardiaSanitizada = ValidationUtils.sanitizeXSS(request.descTardiaFormulaJson());
        String descFaltaSanitizada = ValidationUtils.sanitizeXSS(request.descFaltaFormulaJson());
        String politicaSanitizada = ValidationUtils.sanitizeXSS(request.politicaAusenciaJson());
        ReglaAsistenciaRequest requestSanitizado = new ReglaAsistenciaRequest(
            request.toleranciaMin(),
            descTardiaSanitizada,
            descFaltaSanitizada,
            politicaSanitizada
        );
        var entity = mapper.toEntity(requestSanitizado);
        return mapper.toDto(repository.save(entity));
    }

    @Transactional(readOnly = true)
    public Page<ReglaAsistenciaDTO> listAll(Pageable pageable) {
        return repository.findAll(pageable)
                .map(mapper::toDto)
                ;
    }

    @Transactional(readOnly = true)
    public ReglaAsistenciaDTO findById(Long id) {
        var entity = repository.findById(id)
                .orElseThrow(() -> new ReglaAsistenciaException(MSG_REGLA_NO_ENCONTRADA));
        return mapper.toDto(entity);
    }

    @Transactional
    public ReglaAsistenciaDTO update(Long id, ReglaAsistenciaRequest request) {
        validarRegla(request);
        var entity = repository.findById(id)
                .orElseThrow(() -> new ReglaAsistenciaException(MSG_REGLA_NO_ENCONTRADA));

        entity.setToleranciaMin(request.toleranciaMin());
        entity.setDescTardiaFormulaJson(request.descTardiaFormulaJson());
        entity.setDescFaltaFormulaJson(request.descFaltaFormulaJson());
        entity.setPoliticaAusenciaJson(request.politicaAusenciaJson());

        return mapper.toDto(repository.save(entity));
    }

    @Transactional
    public void delete(Long id) {
        if (repository.findById(id).isEmpty()) {
            throw new ReglaAsistenciaException(MSG_NO_EXISTE_REGLA + id);
        }
        repository.deleteById(id);
    }

    private void validarRegla(ReglaAsistenciaRequest req) {
        ValidationUtils.notNegative(req.toleranciaMin(), MSG_TOLERANCIA_MIN_NEG);
        ValidationUtils.notBlank(req.descTardiaFormulaJson(), MSG_TARDANZA_FORMULA);
        ValidationUtils.notBlank(req.descFaltaFormulaJson(), MSG_FALTA_FORMULA);
    }


    @Transactional(readOnly = true)
    public ResultadoAsistencia evaluarAsistencia(Long idRegla, LocalTime horaEsperada, LocalTime horaMarcacion) {
        var regla = repository.findById(idRegla)
                .orElseThrow(() -> new ReglaAsistenciaException(MSG_REGLA_NO_ENCONTRADA));
        int tolerancia = regla.getToleranciaMin() != null ? regla.getToleranciaMin() : 10;
        long minutosDiferencia = ChronoUnit.MINUTES.between(horaEsperada, horaMarcacion);
        if (minutosDiferencia <= tolerancia) {
            return ResultadoAsistencia.A_TIEMPO;
        }
        int umbralTarde = obtenerUmbralTarde(regla.getDescTardiaFormulaJson());
        int umbralFalta = obtenerUmbralFalta(regla.getDescFaltaFormulaJson());
        if (umbralFalta > 0 && minutosDiferencia > umbralFalta) {
            return ResultadoAsistencia.FALTA;
        }
        else if (umbralTarde > 0 && minutosDiferencia > umbralTarde) {
            return ResultadoAsistencia.TARDANZA;
        }

        return ResultadoAsistencia.TARDANZA;
    }

    /**
     * Extrae el umbral de minutos para considerar falta desde el JSON de la regla.
     * Por defecto retorna 0 si no se puede determinar.
     */
    private int obtenerUmbralFalta(String descFaltaFormulaJson) {
        if (descFaltaFormulaJson == null) return 0;
        try {
            int idx = descFaltaFormulaJson.indexOf("minutosFalta");
            Integer num = getInteger(descFaltaFormulaJson, idx);
            if (num != null) return num;
        } catch (Exception e) {
            // Ignorar y retornar 0
        }
        return 0;
    }

    @Nullable
    private Integer getInteger(String descFaltaFormulaJson, int idx) {
        if (idx >= 0) {
            String sub = descFaltaFormulaJson.substring(idx);
            String[] parts = sub.split(":");
            if (parts.length > 1) {
                String num = parts[1].replaceAll("\\D", "");
                return Integer.parseInt(num);
            }
        }
        return null;
    }

    /**
     * Extrae el umbral de minutos para considerar tardanza desde el JSON de la regla.
     * Por defecto retorna 0 si no se puede determinar.
     */
    private int obtenerUmbralTarde(String descTardiaFormulaJson) {
        if (descTardiaFormulaJson == null) return 0;
        try {
            int idx = descTardiaFormulaJson.indexOf("minutosTarde");
            Integer num = getInteger(descTardiaFormulaJson, idx);
            if (num != null) return num;
        } catch (Exception e) {
            // Ignorar y retornar 0
        }
        return 0;
    }

    /**
     * Calcula el total de minutos de tardanza efectiva, considerando la tolerancia mínima.
     */
    @Transactional(readOnly = true)
    public int calcularMinutosTardanza(Long idRegla, LocalTime horaEsperada, LocalTime horaMarcacion) {
        var regla = repository.findById(idRegla)
                .orElseThrow(() -> new ReglaAsistenciaException(MSG_REGLA_NO_ENCONTRADA));
        int tolerancia = regla.getToleranciaMin() != null ? regla.getToleranciaMin() : 0;
        long minutosDiferencia = ChronoUnit.MINUTES.between(horaEsperada, horaMarcacion);
        if (minutosDiferencia <= tolerancia) {
            return 0;
        }
        return (int) (minutosDiferencia - tolerancia);
    }
}