package org.example.apprrhh.politicaVacaciones.application;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.example.apprrhh.politicaVacaciones.application.dto.PoliticaVacacionesDTO;
import org.example.apprrhh.politicaVacaciones.application.dto.PoliticaVacacionesRequest;
import org.example.apprrhh.politicaVacaciones.application.mapper.PoliticaVacacionesMapper;
import org.example.apprrhh.politicaVacaciones.domain.PoliticaVacaciones;
import org.example.apprrhh.politicaVacaciones.domain.PoliticaVacacionesRepository;
import org.example.apprrhh.politicaVacaciones.infrasctructure.PoliticaVacacionesBusinessException;
import org.example.apprrhh.shared.infrastructure.ValidationUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class PoliticaVacacionesService {
    private final PoliticaVacacionesRepository politicaRepository;
    private final PoliticaVacacionesMapper politicaMapper;
    private final ObjectMapper objectMapper;

    private static final String MSG_NOMBRE_DUPLICADO = "Ya existe una política con el mismo nombre: %s";
    private static final String MSG_FORMATO_REGLAS_INVALIDO = "El formato de reglas JSON no es válido";
    private static final String MSG_REGLAS_FALTANTES = "Las reglas JSON deben incluir prorrateo y carryOver";
    private static final String MSG_JSON_INVALIDO = "Formato JSON inválido en las reglas: %s";
    private static final String MSG_CARRY_OVER_EXCEDE = "El máximo carry-over no puede exceder los días anuales";

    private static final String FIELD_PRORRATEO = "prorrateo";
    private static final String FIELD_CARRY_OVER = "carryOver";
    private static final String FIELD_MAX_DIAS = "maxDias";

    @Transactional(readOnly = true)
    public Page<PoliticaVacacionesDTO> findAll(Pageable pageable) {
        return politicaRepository.findAll(pageable)
                .map(politicaMapper::toDto)
                ;
    }

    @Transactional(readOnly = true)
    public Optional<PoliticaVacacionesDTO> findById(Long id) {
        return politicaRepository.findById(id)
                .map(politicaMapper::toDto);
    }
    private PoliticaVacacionesRequest sanitizeRequest(PoliticaVacacionesRequest request) {
        String nombre = ValidationUtils.sanitizeXSS(request.nombre());
        String reglasJson = ValidationUtils.sanitizeXSS(request.reglasJson());
        return new PoliticaVacacionesRequest(
                nombre,
                request.diasAnuales(),
                reglasJson

        );
    }
    @Transactional
    public PoliticaVacacionesDTO create(PoliticaVacacionesRequest request) {
        PoliticaVacacionesRequest safeRequest = sanitizeRequest(request);
        validateBusinessRules(safeRequest);
        PoliticaVacaciones politica = politicaMapper.toEntity(safeRequest);
        politica = politicaRepository.save(politica);
        return politicaMapper.toDto(politica);
    }
    @Transactional
    public Optional<PoliticaVacacionesDTO> update(Long id, PoliticaVacacionesRequest request) {
        PoliticaVacacionesRequest safeRequest = sanitizeRequest(request);
        validateBusinessRules(safeRequest);
        return politicaRepository.findById(id)
                .map(politica -> {
                    politicaMapper.updateEntityFromRequest(safeRequest, politica);
                    PoliticaVacaciones updatedPolitica = politicaRepository.save(politica);
                    return politicaMapper.toDto(updatedPolitica);
                });
    }
    @Transactional
    public void deleteById(Long id) {
        politicaRepository.deleteById(id);
    }


    private void validateBusinessRules(PoliticaVacacionesRequest request) {
        validateNombreUnico(request);
        validateReglasJson(request.reglasJson());
        validateConsistenciaDiasVsReglas(request);
    }

    private void validateNombreUnico(PoliticaVacacionesRequest request) {
        if (politicaRepository.existsByNombreIgnoreCase(request.nombre())) {
            throw new PoliticaVacacionesBusinessException(
                    MSG_NOMBRE_DUPLICADO.formatted(request.nombre())
            );
        }
    }

    private void validateReglasJson(String reglasJson) {
        try {
            JsonNode jsonNode = objectMapper.readTree(reglasJson);

            // Validar estructura básica del JSON
            if (!jsonNode.isObject()) {
                throw new PoliticaVacacionesBusinessException(MSG_FORMATO_REGLAS_INVALIDO);
            }

            // Validar campos obligatorios en el JSON
            if (!jsonNode.has(FIELD_PRORRATEO) || !jsonNode.has(FIELD_CARRY_OVER)) {
                throw new PoliticaVacacionesBusinessException(
                        MSG_REGLAS_FALTANTES
                );
            }

        } catch (JsonProcessingException e) {
            throw new PoliticaVacacionesBusinessException(
                    MSG_JSON_INVALIDO.formatted(e.getMessage())
            );
        }
    }

    private void validateConsistenciaDiasVsReglas(PoliticaVacacionesRequest request) {
        try {
            JsonNode jsonNode = objectMapper.readTree(request.reglasJson());

            // Validar que el carryOver no exceda los días anuales
            if (jsonNode.has(FIELD_CARRY_OVER)) {
                JsonNode carryOverNode = jsonNode.get(FIELD_CARRY_OVER);
                if (carryOverNode.isObject() && carryOverNode.has(FIELD_MAX_DIAS)) {
                    int maxCarryOver = carryOverNode.get(FIELD_MAX_DIAS).asInt();
                    if (maxCarryOver > request.diasAnuales()) {
                        throw new PoliticaVacacionesBusinessException(
                                MSG_CARRY_OVER_EXCEDE
                        );
                    }
                }
            }

        } catch (JsonProcessingException e) {
            // Ya validado en validateReglasJson
        }
    }


}