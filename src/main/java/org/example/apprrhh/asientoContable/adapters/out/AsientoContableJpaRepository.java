package org.example.apprrhh.asientoContable.adapters.out;

import org.example.apprrhh.asientoContable.domain.AsientoContable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AsientoContableJpaRepository extends JpaRepository<AsientoContable,Long> {
    Page<AsientoContable> findByComprobante_IdComprobante(Long idComprobante, Pageable pageable);

    Page<AsientoContable> findByComprobante_IdComprobanteOrderByIdAsientoContableAsc(Long idComprobante, Pageable pageable);
}
