package com.gustavo.sistemareservas.model; // Ajuste isso se o seu pacote tiver outro nome

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.Data;

@Data // Mágica do Lombok: cria todos os Getters e Setters
@Entity // Mágica do JPA: avisa que essa classe vai virar tabela
public class Espaco {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nome;
    private String tipo;
    private Double taxaReserva;
}