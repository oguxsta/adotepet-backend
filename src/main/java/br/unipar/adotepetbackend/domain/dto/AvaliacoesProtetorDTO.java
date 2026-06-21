package br.unipar.adotepetbackend.domain.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
public class AvaliacoesProtetorDTO {
    private Double media;
    private Long total;
    private List<AvaliacaoDTO> avaliacoes;
}
