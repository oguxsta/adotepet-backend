package br.unipar.adotepetbackend.repository;

import br.unipar.adotepetbackend.domain.entity.Favorito;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface FavoritoRepository extends JpaRepository<Favorito, Integer> {
    List<Favorito> findByUsuarioId(Integer usuarioId);
    Optional<Favorito> findByUsuarioIdAndPetId(Integer usuarioId, Integer petId);
    boolean existsByUsuarioIdAndPetId(Integer usuarioId, Integer petId);
}