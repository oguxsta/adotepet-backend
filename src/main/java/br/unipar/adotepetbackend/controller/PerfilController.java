package br.unipar.adotepetbackend.controller;

import br.unipar.adotepetbackend.domain.entity.Usuario;
import br.unipar.adotepetbackend.service.PerfilService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/perfil")
@RequiredArgsConstructor
public class PerfilController {

    private final PerfilService perfilService;

    @GetMapping
    public ResponseEntity<?> getPerfil(@AuthenticationPrincipal Usuario usuario) {
        return ResponseEntity.ok(perfilService.getPerfil(usuario));
    }

    @PutMapping
    public ResponseEntity<?> atualizar(
            @RequestBody Map<String, String> dados,
            @AuthenticationPrincipal Usuario usuario) {
        perfilService.atualizar(dados, usuario);
        return ResponseEntity.ok(Map.of("mensagem", "Perfil atualizado"));
    }
}