package br.unipar.adotepetbackend.service;

import br.unipar.adotepetbackend.domain.dto.InteresseRecebidoDTO;
import br.unipar.adotepetbackend.domain.dto.MatchDTO;
import br.unipar.adotepetbackend.domain.entity.Interesse;
import br.unipar.adotepetbackend.domain.entity.Pet;
import br.unipar.adotepetbackend.domain.entity.Usuario;
import br.unipar.adotepetbackend.repository.InteresseRepository;
import br.unipar.adotepetbackend.repository.PetRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class InteresseService {

    private final InteresseRepository interesseRepository;
    private final PetRepository petRepository;


    public void enviar(Integer petId, Usuario adotante) {
        Pet pet = petRepository.findById(petId)
                .orElseThrow(() -> new RuntimeException("Pet não encontrado"));

        if (pet.getUsuario().getId().equals(adotante.getId()))
            throw new RuntimeException("Você não pode se interessar pelo seu próprio pet");

        var existente = interesseRepository.findByPetIdAndAdotanteId(petId, adotante.getId());
        if (existente.isPresent()) {
            Interesse i = existente.get();
            if ("ignorado".equals(i.getStatus())) {
                i.setStatus("pendente");
                interesseRepository.save(i);
                return;
            }
            throw new RuntimeException("Você já demonstrou interesse neste pet");
        }

        Interesse i = new Interesse();
        i.setPet(pet);
        i.setAdotante(adotante);
        i.setStatus("pendente");
        interesseRepository.save(i);
    }


    public void passar(Integer petId, Usuario adotante) {

        if (interesseRepository.existsByPetIdAndAdotanteId(petId, adotante.getId()))
            return;

        Pet pet = petRepository.findById(petId)
                .orElseThrow(() -> new RuntimeException("Pet não encontrado"));


        if (pet.getUsuario().getId().equals(adotante.getId()))
            return;

        Interesse i = new Interesse();
        i.setPet(pet);
        i.setAdotante(adotante);
        i.setStatus("ignorado");
        interesseRepository.save(i);
    }


    public void desfazerPassar(Integer petId, Usuario adotante) {
        interesseRepository.findByPetIdAndAdotanteId(petId, adotante.getId())
                .filter(i -> "ignorado".equals(i.getStatus()))
                .ifPresent(interesseRepository::delete);
    }


    public List<InteresseRecebidoDTO> getRecebidos(Usuario protetor) {
        return interesseRepository.findByPet_Usuario_IdOrderByDataInteresseDesc(protetor.getId())
                .stream()
                .filter(i -> !"ignorado".equals(i.getStatus()))
                .map(this::toRecebidoDTO)
                .toList();
    }


    public List<MatchDTO> getMeus(Usuario adotante) {
        return interesseRepository.findByAdotanteIdOrderByDataInteresseDesc(adotante.getId())
                .stream()
                .map(this::toMatchDTO)
                .toList();
    }


    public void aceitar(Integer id, Usuario protetor) {
        Interesse i = buscarComPermissao(id, protetor);
        i.setStatus("aceito");
        interesseRepository.save(i);

        Pet pet = i.getPet();
        pet.setStatus("em_processo");
        petRepository.save(pet);

        interesseRepository.findByPetIdAndStatus(pet.getId(), "pendente").stream()
                .filter(outro -> !outro.getId().equals(i.getId()))
                .forEach(outro -> {
                    outro.setStatus("recusado");
                    interesseRepository.save(outro);
                });
    }


    public void reabrirPet(Integer petId, Usuario protetor) {
        Pet pet = petRepository.findById(petId)
                .orElseThrow(() -> new RuntimeException("Pet não encontrado"));
        if (!pet.getUsuario().getId().equals(protetor.getId()))
            throw new RuntimeException("Sem permissão");

        pet.setStatus("disponivel");
        petRepository.save(pet);

        interesseRepository.findByPetIdAndStatus(petId, "aceito")
                .forEach(i -> {
                    i.setStatus("recusado");
                    interesseRepository.save(i);
                });
    }

    public void recusar(Integer id, Usuario protetor) {
        Interesse i = buscarComPermissao(id, protetor);
        i.setStatus("recusado");
        interesseRepository.save(i);
    }

    private Interesse buscarComPermissao(Integer id, Usuario protetor) {
        Interesse i = interesseRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Interesse não encontrado"));
        if (!i.getPet().getUsuario().getId().equals(protetor.getId()))
            throw new RuntimeException("Sem permissão");
        return i;
    }

    private InteresseRecebidoDTO toRecebidoDTO(Interesse i) {
        return new InteresseRecebidoDTO(
                i.getId(),
                i.getPet().getId(),
                i.getPet().getNome(),
                i.getPet().getFotoUrl(),
                i.getPet().getEspecie(),
                i.getAdotante().getNome(),
                i.getAdotante().getWhatsapp(),
                i.getStatus(),
                i.getDataInteresse().toString()
        );
    }

    private MatchDTO toMatchDTO(Interesse i) {

        boolean aceito = "aceito".equals(i.getStatus());
        return new MatchDTO(
                i.getId(),
                i.getPet().getId(),
                i.getPet().getNome(),
                i.getPet().getFotoUrl(),
                i.getPet().getEspecie(),
                i.getStatus(),
                i.getDataInteresse().toString(),
                i.getPet().getUsuario().getNome(),
                aceito ? i.getPet().getUsuario().getWhatsapp() : null
        );
    }
}
