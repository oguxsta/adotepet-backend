package br.unipar.adotepetbackend.config;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<?> tratarRuntimeException(RuntimeException ex) {
        String mensagem = ex.getMessage() != null ? ex.getMessage() : "Erro ao processar a requisição";
        HttpStatus status = resolverStatus(mensagem);
        return ResponseEntity.status(status).body(Map.of("mensagem", mensagem));
    }

    private HttpStatus resolverStatus(String mensagem) {
        String m = mensagem.toLowerCase();
        if (m.contains("não encontrado") || m.contains("nao encontrado")) {
            return HttpStatus.NOT_FOUND;
        }
        if (m.contains("sem permissão") || m.contains("sem permissao")) {
            return HttpStatus.FORBIDDEN;
        }
        if (m.contains("incorretos") || m.contains("incorreta")) {
            return HttpStatus.UNAUTHORIZED;
        }
        if (m.contains("já cadastrado") || m.contains("ja cadastrado") || m.contains("já favoritado") || m.contains("ja favoritado")
                || m.contains("já demonstrou interesse") || m.contains("ja demonstrou interesse")) {
            return HttpStatus.CONFLICT;
        }
        return HttpStatus.BAD_REQUEST;
    }
}