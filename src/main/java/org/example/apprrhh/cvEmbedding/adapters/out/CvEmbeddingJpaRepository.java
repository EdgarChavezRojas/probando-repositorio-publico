package org.example.apprrhh.cvEmbedding.adapters.out;

import org.example.apprrhh.cvEmbedding.domain.CvEmbedding;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface CvEmbeddingJpaRepository extends JpaRepository<CvEmbedding,Long> {
    List<CvEmbedding> findByCv_IdCv(Long idCv);
    void deleteByCv_IdCvAndModelo(Long idCv, String modelo);
    Optional<CvEmbedding> findByCv_IdCvAndModelo(Long idCv, String modelo);
    void deleteByCv_IdCv(Long idCv);


    // 🔥 Búsqueda semántica usando pgvector (cosine similarity)
    @Query(value = """
    SELECT id_embedding, id_cv, modelo, dim,
           (vector <=> CAST(:queryVector AS vector)) AS distance
    FROM cv_embedding
    WHERE modelo = :modelo
    ORDER BY distance
    LIMIT :k
    """, nativeQuery = true)
    List<Object[]> searchByModelo(
            @Param("modelo") String modelo,
            @Param("queryVector") float[] queryVector,
            @Param("k") int k
    );
}
