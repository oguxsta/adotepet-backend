package br.unipar.adotepetbackend.repository;

import br.unipar.adotepetbackend.domain.entity.PetAtualizacao;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PetAtualizacaoRepository extends JpaRepository<PetAtualizacao, Integer> {
    List<PetAtualizacao> findByPet_CidadeAndPet_StatusOrderByDataPostagemDesc(String cidade, String status);
    List<PetAtualizacao> findByPetIdOrderByDataPostagemDesc(Integer petId);
}
