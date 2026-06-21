package br.unipar.adotepetbackend.service;

import br.unipar.adotepetbackend.domain.dto.PetDetalheDTO;
import br.unipar.adotepetbackend.domain.entity.Favorito;
import br.unipar.adotepetbackend.domain.entity.Pet;
import br.unipar.adotepetbackend.domain.entity.Usuario;
import br.unipar.adotepetbackend.repository.FavoritoRepository;
import br.unipar.adotepetbackend.repository.PetRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class FavoritoService {

    private final FavoritoRepository favoritoRepository;
    private final PetRepository petRepository;

    public List<PetDetalheDTO> getFavoritos(Usuario usuario) {
        return favoritoRepository.findByUsuarioId(usuario.getId())
                .stream()
                .map(f -> {
                    Pet p = f.getPet();
                    return new PetDetalheDTO(
                            p.getId(), p.getNome(), p.getEspecie(), p.getPorte(),
                            p.getSexo(), p.getIdadeEstimada(), p.getCastrado(),
                            p.getVacinado(), p.getBiografia(), p.getStatus(),
                            p.getStatusProcessamento(), p.getFotoUrl(), p.getBairro(),
                            p.getUsuario().getId(), p.getUsuario().getNome(), p.getUsuario().getWhatsapp(),
                            p.getUsuario().getFotoPerfil(), null, null
                    );
                })
                .toList();
    }

    public void adicionar(Integer petId, Usuario usuario) {
        if (favoritoRepository.existsByUsuarioIdAndPetId(usuario.getId(), petId))
            throw new RuntimeException("Já favoritado");
        Pet pet = petRepository.findById(petId)
                .orElseThrow(() -> new RuntimeException("Pet não encontrado"));
        Favorito f = new Favorito();
        f.setUsuario(usuario);
        f.setPet(pet);
        favoritoRepository.save(f);
    }

    public void remover(Integer petId, Usuario usuario) {
        Favorito f = favoritoRepository
                .findByUsuarioIdAndPetId(usuario.getId(), petId)
                .orElseThrow(() -> new RuntimeException("Favorito não encontrado"));
        favoritoRepository.delete(f);
    }
}