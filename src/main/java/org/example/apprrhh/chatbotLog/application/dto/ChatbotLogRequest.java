package org.example.apprrhh.chatbotLog.application.dto;

import jakarta.validation.constraints.NotBlank;

public record ChatbotLogRequest(Long idUsuario,
                                @NotBlank String pregunta,
                                @NotBlank String respuesta,
                                String fuentesCitadas) {
}
