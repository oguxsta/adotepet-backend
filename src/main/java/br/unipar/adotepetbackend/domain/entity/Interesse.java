package br.unipar.adotepetbackend.domain.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "interesse")
public class Interesse {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_pet", nullable = false)
    private Pet pet;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_adotante", nullable = false)
    private Usuario adotante;

    @Column(name = "data_interesse")
    private LocalDateTime dataInteresse = LocalDateTime.now();

    @Column(length = 20)
    private String status = "pendente";
}