package br.unipar.adotepetbackend.repository;

import br.unipar.adotepetbackend.domain.entity.Interesse;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface InteresseRepository extends JpaRepository<Interesse, Integer> {
    boolean existsByPetIdAndAdotanteId(Integer petId, Integer adotanteId);
    List<Interesse> findByPet_Usuario_IdOrderByDataInteresseDesc(Integer usuarioId);
    List<Interesse> findByAdotanteIdOrderByDataInteresseDesc(Integer adotanteId);
    List<Interesse> findByPetIdAndStatus(Integer petId, String status);
    boolean existsByPetIdAndAdotanteIdAndStatus(Integer petId, Integer adotanteId, String status);

    Optional<Interesse> findByPetIdAndAdotanteId(Integer petId, Integer adotanteId);
}
