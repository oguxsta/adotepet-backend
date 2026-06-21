package br.unipar.adotepetbackend.controller;

import br.unipar.adotepetbackend.domain.entity.Usuario;
import br.unipar.adotepetbackend.service.PetService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class PetController {

    private final PetService petService;

    @GetMapping("/pets/radar")
    public ResponseEntity<?> radar(
            @RequestParam String cidade,
            @RequestParam(required = false) String especie,
            @RequestParam(required = false) String porte,
            @RequestParam(required = false) String sexo,
            @RequestParam(required = false) Boolean castrado,
            @RequestParam(required = false) Boolean vacinado,
            @RequestParam(required = false) String bairro) {
        return ResponseEntity.ok(petService.getRadar(cidade, especie, porte, sexo, castrado, vacinado, bairro));
    }

    @GetMapping("/pets/stories")
    public ResponseEntity<?> stories(@RequestParam String cidade) {
        return ResponseEntity.ok(petService.getStoriesFeed(cidade));
    }


    @GetMapping("/pets/disponiveis")
    public ResponseEntity<?> disponiveis(@RequestParam String cidade) {
        return ResponseEntity.ok(petService.getDisponiveis(cidade));
    }

    @PostMapping("/pets/{id}/atualizacoes")
    public ResponseEntity<?> postarAtualizacao(
            @PathVariable Integer id,
            @RequestPart MultipartFile foto,
            @RequestPart(required = false) String legenda,
            @AuthenticationPrincipal Usuario usuario) throws IOException {
        Integer storyId = petService.postarAtualizacao(id, foto, legenda, usuario);
        return ResponseEntity.ok(Map.of("id", storyId));
    }

    @GetMapping("/pets/{id}")
    public ResponseEntity<?> detalhe(@PathVariable Integer id) {
        return ResponseEntity.ok(petService.getDetalhe(id));
    }

    @PostMapping("/pets/novo")
    public ResponseEntity<?> novo(
            @RequestPart MultipartFile foto,
            @RequestPart String nome,
            @RequestPart String especie,
            @RequestPart String porte,
            @RequestPart String sexo,
            @RequestPart String castrado,
            @RequestPart String vacinado,
            @RequestPart String idade_estimada,
            @RequestPart(required = false) String biografia,
            @RequestPart(required = false) String bairro,
            @AuthenticationPrincipal Usuario usuario) throws IOException {
        Integer id = petService.adicionarPet(
                foto, nome, especie, porte, sexo,
                Boolean.parseBoolean(castrado),
                Boolean.parseBoolean(vacinado),
                idade_estimada, biografia, bairro, usuario
        );
        return ResponseEntity.ok(Map.of("id", id));
    }

    @PutMapping("/pets/{id}/status")
    public ResponseEntity<?> status(
            @PathVariable Integer id,
            @RequestBody Map<String, String> body,
            @AuthenticationPrincipal Usuario usuario) {
        petService.atualizarStatus(id, body.get("status"), usuario);
        return ResponseEntity.ok(Map.of("mensagem", "Status atualizado"));
    }


    @PutMapping("/pets/{id}")
    public ResponseEntity<?> editar(
            @PathVariable Integer id,
            @RequestPart(required = false) MultipartFile foto,
            @RequestPart String nome,
            @RequestPart String especie,
            @RequestPart String porte,
            @RequestPart String sexo,
            @RequestPart String castrado,
            @RequestPart String vacinado,
            @RequestPart String idade_estimada,
            @RequestPart(required = false) String biografia,
            @RequestPart(required = false) String bairro,
            @AuthenticationPrincipal Usuario usuario) throws IOException {
        petService.atualizarPet(
                id, foto, nome, especie, porte, sexo,
                Boolean.parseBoolean(castrado),
                Boolean.parseBoolean(vacinado),
                idade_estimada, biografia, bairro, usuario
        );
        return ResponseEntity.ok(Map.of("mensagem", "Pet atualizado"));
    }

    @GetMapping("/meus-pets")
    public ResponseEntity<?> meusPets(@AuthenticationPrincipal Usuario usuario) {
        return ResponseEntity.ok(petService.getMeusPets(usuario));
    }
}