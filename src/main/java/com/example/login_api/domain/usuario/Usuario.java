package com.example.login_api.domain.usuario;

import jakarta.persistence.*;
import lombok.Data;

@Table(name = "Usuario")
@Data
@Entity
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;
    private String nome;
    private String email;
    private String senha;
}
