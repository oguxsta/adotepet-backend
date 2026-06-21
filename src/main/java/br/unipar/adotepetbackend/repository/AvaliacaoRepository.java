package br.unipar.adotepetbackend.repository;

import br.unipar.adotepetbackend.domain.entity.Avaliacao;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface AvaliacaoRepository extends JpaRepository<Avaliacao, Integer> {
    boolean existsByPetIdAndAdotanteId(Integer petId, Integer adotanteId);
    List<Avaliacao> findByProtetorIdOrderByDataDesc(Integer protetorId);

    @Query("select avg(a.nota) from Avaliacao a where a.protetor.id = :protetorId")
    Double mediaPorProtetor(@Param("protetorId") Integer protetorId);

    long countByProtetorId(Integer protetorId);
}
