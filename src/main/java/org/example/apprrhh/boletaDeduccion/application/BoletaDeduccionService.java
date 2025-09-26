package org.example.apprrhh.boletaDeduccion.application;

import lombok.RequiredArgsConstructor;
import org.example.apprrhh.Deduccion.domain.Deduccion;
import org.example.apprrhh.Deduccion.domain.DeduccionRepository;
import org.example.apprrhh.boletaDeduccion.application.dto.BoletaDeduccionDTO;
import org.example.apprrhh.boletaDeduccion.application.dto.BoletaDeduccionRequest;
import org.example.apprrhh.boletaDeduccion.application.mapper.BoletaDeduccionMapper;
import org.example.apprrhh.boletaDeduccion.domain.BoletaDeduccion;
import org.example.apprrhh.boletaDeduccion.domain.BoletaDeduccionId;
import org.example.apprrhh.boletaDeduccion.domain.BoletaDeduccionRepository;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@RequiredArgsConstructor
public class BoletaDeduccionService {

    private final BoletaDeduccionRepository repository;
    private final BoletaDeduccionMapper mapper;
    private final DeduccionRepository deduccionRepository;


    @Transactional
    public BoletaDeduccionDTO crear(BoletaDeduccionRequest request) {
        BoletaDeduccionRequest requestSanitizado = sanitizarYValidarRequest(request);
        BoletaDeduccion entity = mapper.toEntity(requestSanitizado);
        return mapper.toDTO(repository.save(entity));
    }
    @Transactional(readOnly = true)
    public Optional<BoletaDeduccionDTO> obtenerPorId(Long idBoleta, Long idDeduccion) {
        return repository.findById(new BoletaDeduccionId(idBoleta, idDeduccion))
                .map(mapper::toDTO);
    }
    @Transactional(readOnly = true)
    public List<BoletaDeduccionDTO> listarTodos(Pageable pageable) {
        return repository.findAll(pageable).stream().map(mapper::toDTO).toList();
    }
    @Transactional
    public BoletaDeduccionDTO actualizar(Long idBoleta, Long idDeduccion, BoletaDeduccionRequest request) {
        BoletaDeduccionId boletaDeduccionId = new BoletaDeduccionId(idBoleta, idDeduccion);
        BoletaDeduccion entidad = repository.findById(boletaDeduccionId)
                .orElseThrow(() -> new NoSuchElementException("No se encontró la deducción con los IDs proporcionados."));

        BoletaDeduccionRequest requestSanitizado = sanitizarYValidarRequest(request);
        Deduccion deduccion = deduccionRepository.findById(requestSanitizado.idDeduccion()).orElseThrow(
                () -> new NoSuchElementException("No se encontró la deducción con el ID proporcionado.")
        );
        entidad.setDeduccion(deduccion);
        entidad.setMonto(requestSanitizado.monto());
        return mapper.toDTO(repository.save(entidad));
    }
    @Transactional
    public void eliminar(Long idBoleta, Long idDeduccion) {
        repository.deleteById(new BoletaDeduccionId(idBoleta, idDeduccion));
    }
    private BoletaDeduccionRequest sanitizarYValidarRequest(BoletaDeduccionRequest request) {
        if (request.monto() < 0) {
            throw new IllegalArgumentException("El monto de la deducción no puede ser negativo.");
        }
        // Si en el futuro hay campos de texto, sanitizarlos aquí
        Long idBoletaSanitizado = request.idBoleta();
        Long idDeduccionSanitizado = request.idDeduccion();
        Double montoSanitizado = request.monto();
        // Ejemplo para campos de texto:
        // String campoSanitizado = ValidationUtils.sanitizeXSS(request.campo());
        return new BoletaDeduccionRequest(
                idBoletaSanitizado,
                idDeduccionSanitizado,
                montoSanitizado
        );
    }

}