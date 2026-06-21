package br.unipar.adotepetbackend.domain.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;


@Data
@AllArgsConstructor
public class InteresseRecebidoDTO {
    private Integer id;
    @JsonProperty("pet_id")
    private Integer petId;
    @JsonProperty("pet_nome")
    private String petNome;
    @JsonProperty("pet_foto_url")
    private String petFotoUrl;
    @JsonProperty("pet_especie")
    private String petEspecie;
    @JsonProperty("adotante_nome")
    private String adotanteNome;
    @JsonProperty("adotante_whatsapp")
    private String adotanteWhatsapp;
    private String status;
    @JsonProperty("data_interesse")
    private String dataInteresse;
}
