package br.unipar.adotepetbackend.domain.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;


@Data
@Entity
@Table(name = "pet_atualizacao")
public class PetAtualizacao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_pet", nullable = false)
    private Pet pet;

    @Column(name = "foto_url", length = 500, nullable = false)
    private String fotoUrl;

    @Column(length = 300)
    private String legenda;

    @Column(name = "data_postagem")
    private LocalDateTime dataPostagem = LocalDateTime.now();
}
