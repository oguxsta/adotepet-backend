package br.unipar.adotepetbackend.domain.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class AvaliacaoDTO {
    private Integer id;
    @JsonProperty("pet_id")
    private Integer petId;
    @JsonProperty("pet_nome")
    private String petNome;
    @JsonProperty("adotante_nome")
    private String adotanteNome;
    private Integer nota;
    private String comentario;
    private String data;
}
