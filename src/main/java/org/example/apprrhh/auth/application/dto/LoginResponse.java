package org.example.apprrhh.auth.application.dto;

public record LoginResponse(String token) {
    public static LoginResponse bearer(String token) {
        return new LoginResponse(token);
    }
}