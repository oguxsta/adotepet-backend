package br.unipar.adotepetbackend.domain.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class RegisterRequestDTO {
    private String nome;
    private String email;
    private String senha;
    @JsonProperty("tipo_usuario")
    private String tipoUsuario;
    private String whatsapp;
    private String cidade;
}