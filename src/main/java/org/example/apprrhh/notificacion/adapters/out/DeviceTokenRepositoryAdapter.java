package org.example.apprrhh.notificacion.adapters.out;

import lombok.RequiredArgsConstructor;
import org.example.apprrhh.notificacion.domain.DeviceToken;
import org.example.apprrhh.notificacion.domain.DeviceTokenRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class DeviceTokenRepositoryAdapter implements DeviceTokenRepository {

    private final DeviceTokenJpaRepository jpa;

    @Override public DeviceToken save(DeviceToken t) { return jpa.save(t); }
    @Override public List<DeviceToken> findActivosByEmpleado(Long idEmpleado) {
        return jpa.findByEmpleado_IdEmpleadoAndActivoTrue(idEmpleado);
    }
    @Override public Optional<DeviceToken> findByToken(String token) { return jpa.findByToken(token); }
    @Override public boolean existsByToken(String token) { return jpa.existsByToken(token); }
}