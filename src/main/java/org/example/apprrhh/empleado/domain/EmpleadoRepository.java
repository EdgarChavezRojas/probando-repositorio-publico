package org.example.apprrhh.empleado.domain;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface EmpleadoRepository {
    Empleado save(Empleado empleado);
    Optional<Empleado> findById(Long id);
    Page<Empleado> findAll(Pageable pageable);
    void deleteById(Long id);
    Page<Empleado> findByEstado(EstadoEmpleado estado, Pageable pageable);
    Page<Empleado> findByNroDoc(String nroDoc, Pageable pageable);
    Page<Empleado> findByDepartamentoNombreContainingIgnoreCase(String nombre, Pageable pageable);
    Page<Empleado> findBySucursalNombreContainingIgnoreCase(String nombre, Pageable pageable);
    List<Empleado> findByIdEmpleadoList(List<Long> ids) ;
    boolean existsById(Long id);
    boolean existsByNroDocAndTipoDoc(String nroDoc, String tipoDoc);
    Optional<Empleado> findByNroDocAndTipoDoc(String nroDoc, String tipoDoc);
}
