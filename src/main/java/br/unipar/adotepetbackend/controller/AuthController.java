package br.unipar.adotepetbackend.controller;

import br.unipar.adotepetbackend.domain.dto.*;
import br.unipar.adotepetbackend.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/registrar")
    public ResponseEntity<?> registrar(@RequestBody RegisterRequestDTO dto) {
        String msg = authService.registrar(dto);
        return ResponseEntity.ok(Map.of("mensagem", msg));
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequestDTO dto) {
        return ResponseEntity.ok(authService.login(dto));
    }

    @PostMapping("/esqueci-senha")
    public ResponseEntity<?> esqueciSenha(@RequestBody Map<String, String> body) {
        String msg = authService.esqueciSenha(body.get("email"));
        return ResponseEntity.ok(Map.of("mensagem", msg));
    }

    @PostMapping("/redefinir-senha")
    public ResponseEntity<?> redefinirSenha(@RequestBody Map<String, String> body) {
        String msg = authService.redefinirSenha(
                body.get("email"), body.get("codigo"), body.get("novaSenha")
        );
        return ResponseEntity.ok(Map.of("mensagem", msg));
    }
}