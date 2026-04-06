package com.gustavo.sistemareservas.model;

import jakarta.persistence.Entity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@Entity
public class Sindico extends Usuario {

    // Vazio por enquanto
    // Mas ele herda todos os campos de Usuario!
}