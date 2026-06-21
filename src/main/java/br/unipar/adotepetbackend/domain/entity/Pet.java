package br.unipar.adotepetbackend.domain.entity;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "pet")
public class Pet {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, length = 100)
    private String nome;

    @Column(nullable = false, length = 50)
    private String especie;

    @Column(length = 20)
    private String porte;

    @Column(length = 10)
    private String sexo;

    @Column(name = "idade_estimada", length = 50)
    private String idadeEstimada;

    @Column(nullable = false)
    private Boolean castrado = false;

    @Column(nullable = false)
    private Boolean vacinado = false;

    @Column(columnDefinition = "TEXT")
    private String biografia;

    @Column(length = 30)
    private String status = "disponivel";

    @Column(name = "status_processamento", length = 30)
    private String statusProcessamento = "pronto";

    @Column(name = "foto_url", length = 500)
    private String fotoUrl;

    @Column(length = 100)
    private String bairro;

    @Column(name = "lat_aproximada")
    private Double lat;

    @Column(name = "lng_aproximada")
    private Double lng;

    @Column(length = 100)
    private String cidade;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_usuario", nullable = false)
    private Usuario usuario;
}