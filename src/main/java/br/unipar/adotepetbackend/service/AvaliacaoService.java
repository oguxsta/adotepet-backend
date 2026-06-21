package br.unipar.adotepetbackend.service;

import br.unipar.adotepetbackend.domain.dto.AvaliacaoDTO;
import br.unipar.adotepetbackend.domain.dto.AvaliacoesProtetorDTO;
import br.unipar.adotepetbackend.domain.entity.Avaliacao;
import br.unipar.adotepetbackend.domain.entity.Pet;
import br.unipar.adotepetbackend.domain.entity.Usuario;
import br.unipar.adotepetbackend.repository.AvaliacaoRepository;
import br.unipar.adotepetbackend.repository.InteresseRepository;
import br.unipar.adotepetbackend.repository.PetRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AvaliacaoService {

    private final AvaliacaoRepository avaliacaoRepository;
    private final PetRepository petRepository;
    private final InteresseRepository interesseRepository;


    public void avaliar(Integer petId, Integer nota, String comentario, Usuario adotante) {
        if (nota == null || nota < 1 || nota > 5)
            throw new RuntimeException("A nota precisa ser de 1 a 5");

        Pet pet = petRepository.findById(petId)
                .orElseThrow(() -> new RuntimeException("Pet não encontrado"));

        if (!"adotado".equals(pet.getStatus()))
            throw new RuntimeException("Esse pet ainda não foi marcado como adotado");

        boolean foiVoceQueAdotou = interesseRepository
                .existsByPetIdAndAdotanteIdAndStatus(petId, adotante.getId(), "aceito");
        if (!foiVoceQueAdotou)
            throw new RuntimeException("Você não teve um processo de adoção aceito para este pet");

        if (avaliacaoRepository.existsByPetIdAndAdotanteId(petId, adotante.getId()))
            throw new RuntimeException("Você já avaliou esse processo de adoção");

        Avaliacao a = new Avaliacao();
        a.setPet(pet);
        a.setProtetor(pet.getUsuario());
        a.setAdotante(adotante);
        a.setNota(nota);
        a.setComentario(comentario);
        avaliacaoRepository.save(a);
    }


    public AvaliacoesProtetorDTO getDoProtetor(Integer protetorId) {
        List<Avaliacao> avaliacoes = avaliacaoRepository.findByProtetorIdOrderByDataDesc(protetorId);
        Double media = avaliacaoRepository.mediaPorProtetor(protetorId);
        long total = avaliacaoRepository.countByProtetorId(protetorId);

        List<AvaliacaoDTO> dtos = avaliacoes.isEmpty() ? Collections.emptyList() :
                avaliacoes.stream().map(this::toDTO).toList();

        return new AvaliacoesProtetorDTO(media, total, dtos);
    }

    private AvaliacaoDTO toDTO(Avaliacao a) {
        return new AvaliacaoDTO(
                a.getId(), a.getPet().getId(), a.getPet().getNome(),
                a.getAdotante().getNome(), a.getNota(), a.getComentario(),
                a.getData().toString()
        );
    }
}
