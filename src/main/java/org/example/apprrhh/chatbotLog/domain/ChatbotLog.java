package org.example.apprrhh.chatbotLog.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.*;
import org.example.apprrhh.auth.domain.Usuario;

import java.time.LocalDateTime;

@Entity
@Table(name = "chatbot_log")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ChatbotLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_chat")
    private Long idChat;

    @ManyToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(name = "id_usuario")
    private Usuario usuario;

    @NotBlank(message = "La pregunta no puede estar vacía")
    @Column(nullable = false, columnDefinition = "TEXT")
    private String pregunta;

    @NotBlank(message = "La respuesta no puede estar vacía")
    @Column(nullable = false, columnDefinition = "TEXT")
    private String respuesta;

    @Column(name = "fuentes_citadas", columnDefinition = "TEXT")
    private String fuentesCitadas;

    @Column(nullable = false, updatable = false)
    private LocalDateTime ts;
}