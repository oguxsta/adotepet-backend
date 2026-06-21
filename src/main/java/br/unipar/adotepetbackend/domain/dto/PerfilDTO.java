package br.unipar.adotepetbackend.domain.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class PerfilDTO {
    private Integer id;
    private String nome;
    private String email;
    @JsonProperty("tipo_usuario")
    private String tipoUsuario;
    private String whatsapp;
    @JsonProperty("foto_perfil_url")
    private String fotoPerfil;
    @JsonProperty("bio_perfil")
    private String bio;
    private String cidade;
}