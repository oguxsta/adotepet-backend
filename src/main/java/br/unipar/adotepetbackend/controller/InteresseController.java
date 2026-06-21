package br.unipar.adotepetbackend.controller;

import br.unipar.adotepetbackend.domain.entity.Usuario;
import br.unipar.adotepetbackend.service.InteresseService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/interesses")
@RequiredArgsConstructor
public class InteresseController {

    private final InteresseService interesseService;


    @PostMapping("/{petId}")
    public ResponseEntity<?> enviar(@PathVariable Integer petId, @AuthenticationPrincipal Usuario usuario) {
        interesseService.enviar(petId, usuario);
        return ResponseEntity.ok(Map.of("mensagem", "Interesse enviado"));
    }


    @PostMapping("/{petId}/passar")
    public ResponseEntity<?> passar(@PathVariable Integer petId, @AuthenticationPrincipal Usuario usuario) {
        interesseService.passar(petId, usuario);
        return ResponseEntity.ok(Map.of("mensagem", "Pet ignorado"));
    }


    @DeleteMapping("/{petId}/passar")
    public ResponseEntity<?> desfazerPassar(@PathVariable Integer petId, @AuthenticationPrincipal Usuario usuario) {
        interesseService.desfazerPassar(petId, usuario);
        return ResponseEntity.ok(Map.of("mensagem", "Pet restaurado"));
    }


    @GetMapping("/recebidos")
    public ResponseEntity<?> recebidos(@AuthenticationPrincipal Usuario usuario) {
        return ResponseEntity.ok(interesseService.getRecebidos(usuario));
    }


    @GetMapping("/meus")
    public ResponseEntity<?> meus(@AuthenticationPrincipal Usuario usuario) {
        return ResponseEntity.ok(interesseService.getMeus(usuario));
    }

    @PutMapping("/{id}/aceitar")
    public ResponseEntity<?> aceitar(@PathVariable Integer id, @AuthenticationPrincipal Usuario usuario) {
        interesseService.aceitar(id, usuario);
        return ResponseEntity.ok(Map.of("mensagem", "Deu match!"));
    }

    @PutMapping("/{id}/recusar")
    public ResponseEntity<?> recusar(@PathVariable Integer id, @AuthenticationPrincipal Usuario usuario) {
        interesseService.recusar(id, usuario);
        return ResponseEntity.ok(Map.of("mensagem", "Interesse recusado"));
    }


    @PutMapping("/pet/{petId}/reabrir")
    public ResponseEntity<?> reabrirPet(@PathVariable Integer petId, @AuthenticationPrincipal Usuario usuario) {
        interesseService.reabrirPet(petId, usuario);
        return ResponseEntity.ok(Map.of("mensagem", "Pet reaberto para adoção"));
    }
}
