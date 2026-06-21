package br.unipar.adotepetbackend.controller;

import br.unipar.adotepetbackend.domain.entity.Usuario;
import br.unipar.adotepetbackend.service.PerdidoService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;

@RestController
@RequestMapping("/api/perdidos")
@RequiredArgsConstructor
public class PerdidoController {

    private final PerdidoService perdidoService;

    @GetMapping("/radar")
    public ResponseEntity<?> radar(@RequestParam String cidade) {
        return ResponseEntity.ok(perdidoService.getRadar(cidade));
    }

    @GetMapping("/meus")
    public ResponseEntity<?> meus(@AuthenticationPrincipal Usuario usuario) {
        return ResponseEntity.ok(perdidoService.getMeusPerdidos(usuario));
    }

    @PostMapping("/novo")
    public ResponseEntity<?> novo(
            @RequestPart MultipartFile foto,
            @RequestPart(required = false) String nome,
            @RequestPart String especie,
            @RequestPart(required = false) String porte,
            @RequestPart(required = false) String descricao,
            @RequestPart String bairro_desaparecimento,
            @RequestPart(required = false) String data_desaparecimento,
            @AuthenticationPrincipal Usuario usuario) throws IOException {
        Integer id = perdidoService.reportar(
                foto, nome, especie, porte, descricao,
                bairro_desaparecimento, data_desaparecimento, usuario
        );
        return ResponseEntity.ok(Map.of("id", id));
    }

    @PutMapping("/{id}/encontrado")
    public ResponseEntity<?> encontrado(
            @PathVariable Integer id,
            @AuthenticationPrincipal Usuario usuario) {
        perdidoService.marcarEncontrado(id, usuario);
        return ResponseEntity.ok(Map.of("mensagem", "Marcado como encontrado"));
    }
}