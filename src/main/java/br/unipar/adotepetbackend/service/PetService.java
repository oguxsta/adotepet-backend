package br.unipar.adotepetbackend.service;

import br.unipar.adotepetbackend.domain.dto.*;
import br.unipar.adotepetbackend.domain.entity.AnimalPerdido;
import br.unipar.adotepetbackend.domain.entity.Pet;
import br.unipar.adotepetbackend.domain.entity.PetAtualizacao;
import br.unipar.adotepetbackend.domain.entity.Usuario;
import br.unipar.adotepetbackend.repository.AnimalPerdidoRepository;
import br.unipar.adotepetbackend.repository.AvaliacaoRepository;
import br.unipar.adotepetbackend.repository.PetAtualizacaoRepository;
import br.unipar.adotepetbackend.repository.PetRepository;
import br.unipar.adotepetbackend.repository.UsuarioRepository;
import br.unipar.adotepetbackend.util.CloudinaryService;
import br.unipar.adotepetbackend.util.GeocodingService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

@Service
@RequiredArgsConstructor
public class PetService {

    private final PetRepository petRepository;
    private final UsuarioRepository usuarioRepository;
    private final CloudinaryService cloudinaryService;
    private final GeocodingService geocodingService;
    private final PetAtualizacaoRepository atualizacaoRepository;
    private final AvaliacaoRepository avaliacaoRepository;
    private final AnimalPerdidoRepository perdidoRepository;

    public List<PetRadarDTO> getRadar(String cidade, String especie,
                                      String porte, String sexo,
                                      Boolean castrado, Boolean vacinado,
                                      String bairro) {
        return petRepository.findRadar(cidade, especie, porte, sexo, castrado, vacinado, bairro)
                .stream()
                .map(p -> new PetRadarDTO(
                        p.getId(), p.getNome(), p.getEspecie(), p.getPorte(),
                        p.getFotoUrl(), p.getBairro(), p.getLat(), p.getLng()
                ))
                .toList();
    }


    public List<PetDetalheDTO> getDisponiveis(String cidade) {
        return petRepository.findByCidadeAndStatus(cidade, "disponivel")
                .stream()
                .map(this::toDetalhe)
                .toList();
    }


    public List<PetAtualizacaoDTO> getStoriesFeed(String cidade) {
        Stream<PetAtualizacaoDTO> deAtualizacoes = atualizacaoRepository
                .findByPet_CidadeAndPet_StatusOrderByDataPostagemDesc(cidade, "disponivel")
                .stream()
                .map(this::toAtualizacaoDTO);

        Stream<PetAtualizacaoDTO> dePerdidos = perdidoRepository
                .findByCidadeAndStatus(cidade, "perdido")
                .stream()
                .map(this::toPerdidoStoryDTO);

        return Stream.concat(deAtualizacoes, dePerdidos)
                .sorted(Comparator.comparing(PetAtualizacaoDTO::getDataPostagem).reversed())
                .toList();
    }


    public Integer postarAtualizacao(Integer petId, MultipartFile foto, String legenda, Usuario usuario) throws IOException {
        Pet pet = petRepository.findById(petId)
                .orElseThrow(() -> new RuntimeException("Pet não encontrado"));
        if (!pet.getUsuario().getId().equals(usuario.getId()))
            throw new RuntimeException("Sem permissão");

        String fotoUrl = cloudinaryService.upload(foto, "pets");
        PetAtualizacao a = new PetAtualizacao();
        a.setPet(pet);
        a.setFotoUrl(fotoUrl);
        a.setLegenda(legenda);
        return atualizacaoRepository.save(a).getId();
    }

    public PetDetalheDTO getDetalhe(Integer id) {
        Pet p = petRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Pet não encontrado"));
        PetDetalheDTO dto = toDetalhe(p);

        Integer protetorId = p.getUsuario().getId();
        dto.setNotaMediaProtetor(avaliacaoRepository.mediaPorProtetor(protetorId));
        dto.setTotalAvaliacoesProtetor(avaliacaoRepository.countByProtetorId(protetorId));
        return dto;
    }

    public Integer adicionarPet(MultipartFile foto, String nome, String especie,
                                String porte, String sexo, Boolean castrado,
                                Boolean vacinado, String idadeEstimada,
                                String biografia, String bairro, Usuario usuario) throws IOException {


        Usuario u = usuarioRepository.findById(usuario.getId())
                .orElse(usuario);

        String cidadeUsuario = u.getCidade() != null ? u.getCidade() : "";
        String bairroFinal   = bairro != null && !bairro.isBlank() ? bairro : cidadeUsuario;

        String fotoUrl = cloudinaryService.upload(foto, "pets");
        double[] coords = geocodingService.geocodificar(bairroFinal, cidadeUsuario);

        Pet pet = new Pet();
        pet.setNome(nome);
        pet.setEspecie(especie);
        pet.setPorte(porte);
        pet.setSexo(sexo);
        pet.setCastrado(castrado);
        pet.setVacinado(vacinado);
        pet.setIdadeEstimada(idadeEstimada);
        pet.setBiografia(biografia);
        pet.setFotoUrl(fotoUrl);
        pet.setCidade(cidadeUsuario);
        pet.setBairro(bairroFinal);
        pet.setLat(coords[0]);
        pet.setLng(coords[1]);
        pet.setUsuario(u);
        Pet salvo = petRepository.save(pet);


        PetAtualizacao primeiraAtualizacao = new PetAtualizacao();
        primeiraAtualizacao.setPet(salvo);
        primeiraAtualizacao.setFotoUrl(fotoUrl);
        primeiraAtualizacao.setLegenda("Disponível para adoção! 🐾");
        atualizacaoRepository.save(primeiraAtualizacao);

        return salvo.getId();
    }

    public void atualizarStatus(Integer id, String status, Usuario usuario) {
        Pet pet = petRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Pet não encontrado"));
        if (!pet.getUsuario().getId().equals(usuario.getId()))
            throw new RuntimeException("Sem permissão");
        pet.setStatus(status);
        petRepository.save(pet);
    }


    public void atualizarPet(Integer id, MultipartFile foto, String nome, String especie,
                              String porte, String sexo, Boolean castrado,
                              Boolean vacinado, String idadeEstimada,
                              String biografia, String bairro, Usuario usuario) throws IOException {
        Pet pet = petRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Pet não encontrado"));
        if (!pet.getUsuario().getId().equals(usuario.getId()))
            throw new RuntimeException("Sem permissão");

        String bairroFinal = bairro != null && !bairro.isBlank() ? bairro : pet.getBairro();
        if (!bairroFinal.equals(pet.getBairro())) {
            double[] coords = geocodingService.geocodificar(bairroFinal, pet.getCidade());
            pet.setLat(coords[0]);
            pet.setLng(coords[1]);
            pet.setBairro(bairroFinal);
        }

        if (foto != null && !foto.isEmpty()) {
            pet.setFotoUrl(cloudinaryService.upload(foto, "pets"));
        }

        pet.setNome(nome);
        pet.setEspecie(especie);
        pet.setPorte(porte);
        pet.setSexo(sexo);
        pet.setCastrado(castrado);
        pet.setVacinado(vacinado);
        pet.setIdadeEstimada(idadeEstimada);
        pet.setBiografia(biografia);
        petRepository.save(pet);
    }

    public List<PetDetalheDTO> getMeusPets(Usuario usuario) {
        return petRepository.findByUsuarioId(usuario.getId())
                .stream()
                .map(this::toDetalhe)
                .toList();
    }

    private PetDetalheDTO toDetalhe(Pet p) {
        return new PetDetalheDTO(
                p.getId(), p.getNome(), p.getEspecie(), p.getPorte(),
                p.getSexo(), p.getIdadeEstimada(), p.getCastrado(),
                p.getVacinado(), p.getBiografia(), p.getStatus(),
                p.getStatusProcessamento(), p.getFotoUrl(), p.getBairro(),
                p.getUsuario().getId(), p.getUsuario().getNome(), p.getUsuario().getWhatsapp(),
                p.getUsuario().getFotoPerfil(), null, null
        );
    }

    private PetAtualizacaoDTO toAtualizacaoDTO(PetAtualizacao a) {
        Pet p = a.getPet();
        return new PetAtualizacaoDTO(
                a.getId(), p.getId(), p.getNome(), p.getEspecie(), p.getPorte(),
                p.getBairro(), p.getIdadeEstimada(), p.getCastrado(), p.getVacinado(),
                a.getFotoUrl(), a.getLegenda(), a.getDataPostagem().toString(),
                p.getUsuario().getId(), p.getUsuario().getNome(), p.getUsuario().getWhatsapp(),
                p.getUsuario().getFotoPerfil(), "pet"
        );
    }


    private PetAtualizacaoDTO toPerdidoStoryDTO(AnimalPerdido a) {
        return new PetAtualizacaoDTO(
                -a.getId(), -a.getId(),
                a.getNome() != null && !a.getNome().isBlank() ? a.getNome() : "Animal perdido",
                a.getEspecie(), a.getPorte(), a.getBairroDesaparecimento(), null,
                false, false,
                a.getFotoUrl(), "⚠️ Animal perdido — ajude a encontrar!",
                a.getDataCadastro().toString(),
                a.getUsuario().getId(), a.getUsuario().getNome(), a.getUsuario().getWhatsapp(),
                a.getUsuario().getFotoPerfil(), "perdido"
        );
    }
}
