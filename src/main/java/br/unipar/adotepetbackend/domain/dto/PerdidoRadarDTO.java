package br.unipar.adotepetbackend.domain.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class PerdidoRadarDTO {
    private Integer id;
    private String nome;
    private String especie;
    private String porte;
    @JsonProperty("foto_url")
    private String fotoUrl;
    @JsonProperty("bairro_desaparecimento")
    private String bairro;
    @JsonProperty("data_desaparecimento")
    private String dataDesaparecimento;
    @JsonProperty("data_cadastro")
    private String dataCadastro;
    @JsonProperty("lat_aproximada")
    private Double lat;
    @JsonProperty("lng_aproximada")
    private Double lng;
    @JsonProperty("whatsapp_dono")
    private String whatsappDono;
    private String status;

    @JsonProperty("id_usuario")
    private Integer idUsuario;
}