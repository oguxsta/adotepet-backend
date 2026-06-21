package br.unipar.adotepetbackend.domain.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;


@Data
@AllArgsConstructor
public class PetAtualizacaoDTO {
    private Integer id;
    @JsonProperty("pet_id")
    private Integer petId;
    @JsonProperty("pet_nome")
    private String petNome;
    @JsonProperty("pet_especie")
    private String petEspecie;
    @JsonProperty("pet_porte")
    private String petPorte;
    @JsonProperty("pet_bairro")
    private String petBairro;
    @JsonProperty("pet_idade_estimada")
    private String petIdadeEstimada;
    private Boolean castrado;
    private Boolean vacinado;
    @JsonProperty("foto_url")
    private String fotoUrl;
    private String legenda;
    @JsonProperty("data_postagem")
    private String dataPostagem;
    @JsonProperty("id_protetor")
    private Integer idProtetor;
    @JsonProperty("nome_protetor")
    private String nomeProtetor;
    @JsonProperty("whatsapp_protetor")
    private String whatsappProtetor;
    @JsonProperty("foto_protetor")
    private String fotoProtetor;

    private String tipo;
}
