package org.example.apprrhh.auth.adapters.out.security;

import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class IssuedAfterStore {
    private final Map<String, Instant> map = new ConcurrentHashMap<>();

    public void setNow(String subject, Instant issuedAt) {
        map.put(subject, issuedAt);
    }

    public Instant get(String subject) {
        return map.get(subject);
    }
}