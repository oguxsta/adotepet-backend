package br.unipar.adotepetbackend.repository;

import br.unipar.adotepetbackend.domain.entity.AnimalPerdido;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface AnimalPerdidoRepository extends JpaRepository<AnimalPerdido, Integer> {
    List<AnimalPerdido> findByCidadeAndStatus(String cidade, String status);
    List<AnimalPerdido> findByUsuarioIdOrderByDataCadastroDesc(Integer usuarioId);
}