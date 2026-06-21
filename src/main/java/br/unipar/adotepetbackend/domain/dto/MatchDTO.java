package br.unipar.adotepetbackend.domain.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;


@Data
@AllArgsConstructor
public class MatchDTO {
    private Integer id;
    @JsonProperty("pet_id")
    private Integer petId;
    @JsonProperty("pet_nome")
    private String petNome;
    @JsonProperty("pet_foto_url")
    private String petFotoUrl;
    @JsonProperty("pet_especie")
    private String petEspecie;
    private String status;
    @JsonProperty("data_interesse")
    private String dataInteresse;
    @JsonProperty("protetor_nome")
    private String protetorNome;
    @JsonProperty("protetor_whatsapp")
    private String protetorWhatsapp;
}
