package org.example.apprrhh.shared.domain;

import java.time.Instant;

public interface DomainEvent {
    String type();
    Instant occurredOn();
}
