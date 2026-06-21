package br.unipar.adotepetbackend.service;

import br.unipar.adotepetbackend.config.JwtUtil;
import br.unipar.adotepetbackend.domain.dto.*;
import br.unipar.adotepetbackend.domain.entity.Usuario;
import br.unipar.adotepetbackend.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    private static final SecureRandom RANDOM = new SecureRandom();

    public String registrar(RegisterRequestDTO dto) {
        if (usuarioRepository.existsByEmail(dto.getEmail()))
            throw new RuntimeException("E-mail já cadastrado");

        Usuario u = new Usuario();
        u.setNome(dto.getNome());
        u.setEmail(dto.getEmail());
        u.setSenha(passwordEncoder.encode(dto.getSenha()));
        u.setTipoUsuario(dto.getTipoUsuario() != null ? dto.getTipoUsuario() : "adotante");
        u.setWhatsapp(dto.getWhatsapp());
        u.setCidade(dto.getCidade());
        usuarioRepository.save(u);
        return "Conta criada com sucesso!";
    }

    public LoginResponseDTO login(LoginRequestDTO dto) {
        Usuario u = usuarioRepository.findByEmail(dto.getEmail())
                .orElseThrow(() -> new RuntimeException("E-mail ou senha incorretos"));

        if (!passwordEncoder.matches(dto.getSenha(), u.getSenha()))
            throw new RuntimeException("E-mail ou senha incorretos");

        String token = jwtUtil.gerarToken(u.getEmail());
        UsuarioDTO usuarioDTO = new UsuarioDTO(
                u.getId(), u.getNome(), u.getTipoUsuario(),
                u.getWhatsapp(), u.getFotoPerfil(), u.getCidade()
        );
        return new LoginResponseDTO(token, usuarioDTO);
    }


    public String esqueciSenha(String email) {
        usuarioRepository.findByEmail(email).ifPresent(u -> {
            String codigo = String.format("%06d", RANDOM.nextInt(1_000_000));
            u.setCodigoRecuperacao(codigo);
            u.setCodigoRecuperacaoExpira(LocalDateTime.now().plusMinutes(15));
            usuarioRepository.save(u);
            log.info("[RECUPERAÇÃO DE SENHA] e-mail={} código={} (válido 15 min)", email, codigo);
        });
        return "Se esse e-mail estiver cadastrado, um código de recuperação foi gerado.";
    }

    public String redefinirSenha(String email, String codigo, String novaSenha) {
        Usuario u = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Código inválido ou expirado"));

        boolean codigoValido = u.getCodigoRecuperacao() != null
                && u.getCodigoRecuperacao().equals(codigo)
                && u.getCodigoRecuperacaoExpira() != null
                && u.getCodigoRecuperacaoExpira().isAfter(LocalDateTime.now());

        if (!codigoValido)
            throw new RuntimeException("Código inválido ou expirado");

        u.setSenha(passwordEncoder.encode(novaSenha));
        u.setCodigoRecuperacao(null);
        u.setCodigoRecuperacaoExpira(null);
        usuarioRepository.save(u);
        return "Senha redefinida com sucesso!";
    }
}
