package org.example.apprrhh.chatbotLog.adapters.out;

import org.example.apprrhh.chatbotLog.application.dto.AlertaPreguntaDTO;
import org.example.apprrhh.chatbotLog.application.dto.ConteoTemporalDTO;
import org.example.apprrhh.chatbotLog.domain.ChatbotLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface ChatbotLogJpaRepository extends JpaRepository<ChatbotLog, Long> {
    Page<ChatbotLog> findByUsuario_IdUsuario(Long idUsuario, Pageable pageable);

    @Query("SELECT c.pregunta, COUNT(c) FROM ChatbotLog c GROUP BY c.pregunta ORDER BY COUNT(c) DESC")
    List<Object[]> obtenerPreguntasFrecuentes();

    @Query("SELECT c.usuario.idUsuario, COUNT(c) FROM ChatbotLog c GROUP BY c.usuario.idUsuario ORDER BY COUNT(c) DESC")
    List<Object[]> usuariosMasActivos();


    Page<ChatbotLog> findByPreguntaContainingIgnoreCase(String keyword, Pageable pageable);
    Page<ChatbotLog> findByTsBetween(LocalDateTime inicio, LocalDateTime fin, Pageable pageable);


    @Query("""
        SELECT new org.example.apprrhh.chatbotLog.application.dto.ConteoTemporalDTO(
            DATE(c.ts), COUNT(c)
        )
        FROM ChatbotLog c
        GROUP BY DATE(c.ts)
        ORDER BY DATE(c.ts)
    """)
    List<ConteoTemporalDTO> conteoPorDia();

    @Query("""
        SELECT new org.example.apprrhh.chatbotLog.application.dto.AlertaPreguntaDTO(
            c.pregunta, COUNT(c)
        )
        FROM ChatbotLog c
        WHERE c.ts BETWEEN :desde AND :hasta
        GROUP BY c.pregunta
        HAVING COUNT(c) >= :umbral
        ORDER BY COUNT(c) DESC
    """)
    List<AlertaPreguntaDTO> detectarPreguntasRecurrentes(
            @Param("desde") LocalDateTime desde,
            @Param("hasta") LocalDateTime hasta,
            @Param("umbral") Long umbral
    );
}
