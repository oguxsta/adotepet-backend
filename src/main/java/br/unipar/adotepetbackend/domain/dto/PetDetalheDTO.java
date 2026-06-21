package br.unipar.adotepetbackend.domain.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class PetDetalheDTO {
    private Integer id;
    private String nome;
    private String especie;
    private String porte;
    private String sexo;
    @JsonProperty("idade_estimada")
    private String idadeEstimada;
    private Boolean castrado;
    private Boolean vacinado;
    private String biografia;
    private String status;
    @JsonProperty("status_processamento")
    private String statusProcessamento;
    @JsonProperty("foto_url")
    private String fotoUrl;
    private String bairro;

    @JsonProperty("id_protetor")
    private Integer idProtetor;
    @JsonProperty("nome_protetor")
    private String nomeProtetor;
    @JsonProperty("whatsapp_protetor")
    private String whatsappProtetor;
    @JsonProperty("foto_protetor")
    private String fotoProtetor;

    @JsonProperty("nota_media_protetor")
    private Double notaMediaProtetor;
    @JsonProperty("total_avaliacoes_protetor")
    private Long totalAvaliacoesProtetor;
}