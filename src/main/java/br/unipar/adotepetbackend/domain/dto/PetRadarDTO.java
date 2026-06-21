package br.unipar.adotepetbackend.domain.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class PetRadarDTO {
    private Integer id;
    private String nome;
    private String especie;
    private String porte;
    @JsonProperty("foto_url")
    private String fotoUrl;
    private String bairro;
    @JsonProperty("lat_aproximada")
    private Double lat;
    @JsonProperty("lng_aproximada")
    private Double lng;
}