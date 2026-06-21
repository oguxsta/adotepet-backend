package br.unipar.adotepetbackend.repository;

import br.unipar.adotepetbackend.domain.entity.Pet;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface PetRepository extends JpaRepository<Pet, Integer> {

    @Query(value = """
    SELECT * FROM pet p
    WHERE p.cidade = :cidade
    AND p.status = 'disponivel'
    AND (:especie  IS NULL OR p.especie  = :especie)
    AND (:porte    IS NULL OR p.porte    = :porte)
    AND (:sexo     IS NULL OR p.sexo     = :sexo)
    AND (:castrado IS NULL OR p.castrado = :castrado)
    AND (:vacinado IS NULL OR p.vacinado = :vacinado)
    AND (:bairro   IS NULL OR p.bairro   ILIKE CONCAT('%', :bairro, '%'))
""", nativeQuery = true)
    List<Pet> findRadar(
            @Param("cidade")   String cidade,
            @Param("especie")  String especie,
            @Param("porte")    String porte,
            @Param("sexo")     String sexo,
            @Param("castrado") Boolean castrado,
            @Param("vacinado") Boolean vacinado,
            @Param("bairro")   String bairro
    );

    List<Pet> findByCidadeAndStatus(String cidade, String status);
    List<Pet> findByUsuarioId(Integer usuarioId);
}