package br.unipar.adotepetbackend.domain.entity;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "usuario")
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, length = 100)
    private String nome;

    @Column(nullable = false, unique = true, length = 150)
    private String email;

    @Column(nullable = false)
    private String senha;

    @Column(name = "tipo_usuario", nullable = false, length = 20)
    private String tipoUsuario = "adotante";

    @Column(length = 20)
    private String whatsapp;

    @Column(name = "foto_perfil_url", length = 500)
    private String fotoPerfil;

    @Column(name = "bio_perfil", columnDefinition = "TEXT")
    private String bioPerfil;

    @Column(length = 100)
    private String cidade;


    @Column(name = "codigo_recuperacao", length = 6)
    private String codigoRecuperacao;

    @Column(name = "codigo_recuperacao_expira")
    private java.time.LocalDateTime codigoRecuperacaoExpira;
}