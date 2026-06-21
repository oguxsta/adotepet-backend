package br.unipar.adotepetbackend.domain.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "animal_perdido")
public class AnimalPerdido {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(length = 100)
    private String nome;

    @Column(nullable = false, length = 50)
    private String especie;

    @Column(length = 20)
    private String porte;

    @Column(columnDefinition = "TEXT")
    private String descricao;

    @Column(name = "foto_url", nullable = false, length = 500)
    private String fotoUrl;

    @Column(name = "bairro_desaparecimento", nullable = false, length = 100)
    private String bairroDesaparecimento;

    @Column(nullable = false, length = 100)
    private String cidade;

    @Column(name = "data_desaparecimento")
    private LocalDate dataDesaparecimento;

    @Column(name = "data_cadastro")
    private LocalDateTime dataCadastro = LocalDateTime.now();

    @Column(name = "lat_aproximada")
    private Double lat;

    @Column(name = "lng_aproximada")
    private Double lng;

    @Column(length = 20)
    private String status = "perdido";

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_usuario", nullable = false)
    private Usuario usuario;
}