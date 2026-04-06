package com.gustavo.sistemareservas.model;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
// Essa anotação avisa o banco: "Crie uma tabela para o Usuario e conecte com as tabelas filhas (Morador/Sindico)"
@Inheritance(strategy = InheritanceType.JOINED)
public abstract class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nome;
    private String email;
    private String senha;
    private Boolean status;
    private String unidade;

}