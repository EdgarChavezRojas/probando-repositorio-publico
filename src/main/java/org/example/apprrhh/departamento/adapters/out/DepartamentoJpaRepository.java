package org.example.apprrhh.departamento.adapters.out;

import org.example.apprrhh.departamento.domain.Departamento;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DepartamentoJpaRepository extends JpaRepository<Departamento, Long> {
    boolean existsByNombre(String nombre);
    List<Departamento> findByNombreContainingIgnoreCase(String nombre);

    Page<Departamento> findByEstado(Boolean estado, Pageable pageable);
}
