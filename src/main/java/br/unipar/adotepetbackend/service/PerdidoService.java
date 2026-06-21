package br.unipar.adotepetbackend.service;

import br.unipar.adotepetbackend.domain.dto.PerdidoRadarDTO;
import br.unipar.adotepetbackend.domain.entity.AnimalPerdido;
import br.unipar.adotepetbackend.domain.entity.Usuario;
import br.unipar.adotepetbackend.repository.AnimalPerdidoRepository;
import br.unipar.adotepetbackend.util.CloudinaryService;
import br.unipar.adotepetbackend.util.GeocodingService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PerdidoService {

    private final AnimalPerdidoRepository perdidoRepository;
    private final CloudinaryService cloudinaryService;
    private final GeocodingService geocodingService;

    public List<PerdidoRadarDTO> getRadar(String cidade) {
        return perdidoRepository.findByCidadeAndStatus(cidade, "perdido")
                .stream()
                .map(this::toDTO)
                .toList();
    }

    public List<PerdidoRadarDTO> getMeusPerdidos(Usuario usuario) {
        return perdidoRepository.findByUsuarioIdOrderByDataCadastroDesc(usuario.getId())
                .stream()
                .map(this::toDTO)
                .toList();
    }

    public Integer reportar(MultipartFile foto, String nome, String especie,
                            String porte, String descricao, String bairro,
                            String dataDesaparecimento, Usuario usuario) throws IOException {
        String fotoUrl = cloudinaryService.upload(foto, "perdidos");
        double[] coords = geocodingService.geocodificar(bairro, usuario.getCidade());

        AnimalPerdido a = new AnimalPerdido();
        a.setNome(nome);
        a.setEspecie(especie);
        a.setPorte(porte);
        a.setDescricao(descricao);
        a.setFotoUrl(fotoUrl);
        a.setBairroDesaparecimento(bairro);
        a.setCidade(usuario.getCidade());
        a.setLat(coords[0]);
        a.setLng(coords[1]);
        a.setUsuario(usuario);
        if (dataDesaparecimento != null && !dataDesaparecimento.isBlank())
            a.setDataDesaparecimento(LocalDate.parse(dataDesaparecimento));
        return perdidoRepository.save(a).getId();
    }

    public void marcarEncontrado(Integer id, Usuario usuario) {
        AnimalPerdido a = perdidoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Registro não encontrado"));
        if (!a.getUsuario().getId().equals(usuario.getId()))
            throw new RuntimeException("Sem permissão");
        a.setStatus("encontrado");
        perdidoRepository.save(a);
    }

    private PerdidoRadarDTO toDTO(AnimalPerdido a) {
        return new PerdidoRadarDTO(
                a.getId(), a.getNome(), a.getEspecie(), a.getPorte(),
                a.getFotoUrl(), a.getBairroDesaparecimento(),
                a.getDataDesaparecimento() != null ? a.getDataDesaparecimento().toString() : null,
                a.getDataCadastro().toString(),
                a.getLat(), a.getLng(),
                a.getUsuario().getWhatsapp(),
                a.getStatus(),
                a.getUsuario().getId()
        );
    }
}