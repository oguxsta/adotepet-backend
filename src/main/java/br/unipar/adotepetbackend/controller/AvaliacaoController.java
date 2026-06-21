package br.unipar.adotepetbackend.controller;

import br.unipar.adotepetbackend.domain.entity.Usuario;
import br.unipar.adotepetbackend.service.AvaliacaoService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/avaliacoes")
@RequiredArgsConstructor
public class AvaliacaoController {

    private final AvaliacaoService avaliacaoService;


    @PostMapping
    public ResponseEntity<?> avaliar(
            @RequestBody Map<String, Object> body,
            @AuthenticationPrincipal Usuario usuario) {
        Integer petId = (Integer) body.get("petId");
        Integer nota = (Integer) body.get("nota");
        String comentario = (String) body.get("comentario");
        avaliacaoService.avaliar(petId, nota, comentario, usuario);
        return ResponseEntity.ok(Map.of("mensagem", "Avaliação enviada, obrigado!"));
    }


    @GetMapping("/protetor/{protetorId}")
    public ResponseEntity<?> doProtetor(@PathVariable Integer protetorId) {
        return ResponseEntity.ok(avaliacaoService.getDoProtetor(protetorId));
    }
}
