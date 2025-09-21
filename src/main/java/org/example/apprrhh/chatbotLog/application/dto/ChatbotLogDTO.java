package org.example.apprrhh.chatbotLog.application.dto;

import java.time.LocalDateTime;

public record ChatbotLogDTO(Long idChat,
                            Long idUsuario,
                            String pregunta,
                            String respuesta,
                            String fuentesCitadas,
                            LocalDateTime ts) {
}
