package br.unipar.adotepetbackend.controller;

import br.unipar.adotepetbackend.domain.entity.Usuario;
import br.unipar.adotepetbackend.service.FavoritoService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/favoritos")
@RequiredArgsConstructor
public class FavoritoController {

    private final FavoritoService favoritoService;

    @GetMapping
    public ResponseEntity<?> listar(@AuthenticationPrincipal Usuario usuario) {
        return ResponseEntity.ok(favoritoService.getFavoritos(usuario));
    }

    @PostMapping("/{petId}")
    public ResponseEntity<?> adicionar(
            @PathVariable Integer petId,
            @AuthenticationPrincipal Usuario usuario) {
        favoritoService.adicionar(petId, usuario);
        return ResponseEntity.ok(Map.of("mensagem", "Favoritado"));
    }

    @DeleteMapping("/{petId}")
    public ResponseEntity<?> remover(
            @PathVariable Integer petId,
            @AuthenticationPrincipal Usuario usuario) {
        favoritoService.remover(petId, usuario);
        return ResponseEntity.ok(Map.of("mensagem", "Removido dos favoritos"));
    }
}