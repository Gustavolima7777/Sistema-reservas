package com.gustavo.sistemareservas.model;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
public class Espaco {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nome;
    private String tipo;
    private Double taxaReserva;

    // Adicionado para o Soft Delete solicitado pela professora
    private boolean ativo = true;
}