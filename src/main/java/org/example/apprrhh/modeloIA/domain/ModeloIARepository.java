package org.example.apprrhh.modeloIA.domain;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface ModeloIARepository {
    ModeloIA save(ModeloIA modelo);
    Optional<ModeloIA> findById(Long id);
    boolean existsByNombreAndVersion(String nombre, String version);
    Page<ModeloIA> findAll(Pageable pageable);
    Page<ModeloIA> findByTipo(TipoModelo tipo, Pageable pageable);
    Page<ModeloIA> findByPeriodo(LocalDateTime desde, LocalDateTime hasta, Pageable pageable);
    void deleteById(Long id);
    List<ModeloIA> findVersionesByNombre( String nombre);
    Page<ModeloIA> findRecientes(Pageable pageable);
    boolean existsById(Long id);
    List<Object[]> obtenerEstadisticasGlobales();
    Optional<ModeloIA> findByNombreAndVersion(String nombre, String version);
}
