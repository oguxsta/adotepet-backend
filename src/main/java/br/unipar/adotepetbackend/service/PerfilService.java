package br.unipar.adotepetbackend.service;

import br.unipar.adotepetbackend.domain.dto.PerfilDTO;
import br.unipar.adotepetbackend.domain.entity.Usuario;
import br.unipar.adotepetbackend.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
@RequiredArgsConstructor
public class PerfilService {

    private final UsuarioRepository usuarioRepository;

    public PerfilDTO getPerfil(Usuario usuario) {
        Usuario u = usuarioRepository.findById(usuario.getId())
                .orElseThrow(() -> new RuntimeException("Usuário não encontrado"));
        return new PerfilDTO(
                u.getId(), u.getNome(), u.getEmail(),
                u.getTipoUsuario(), u.getWhatsapp(),
                u.getFotoPerfil(), u.getBioPerfil(),
                u.getCidade()
        );
    }

    public void atualizar(Map<String, String> dados, Usuario usuario) {
        if (dados.containsKey("nome"))      usuario.setNome(dados.get("nome"));
        if (dados.containsKey("whatsapp"))  usuario.setWhatsapp(dados.get("whatsapp"));
        if (dados.containsKey("bio_perfil")) usuario.setBioPerfil(dados.get("bio_perfil"));
        if (dados.containsKey("cidade"))    usuario.setCidade(dados.get("cidade"));
        usuarioRepository.save(usuario);
    }
}