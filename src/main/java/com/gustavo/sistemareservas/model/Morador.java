package com.gustavo.sistemareservas.model;

import jakarta.persistence.Entity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = true) // Necessário quando usamos herança com o Lombok
@Entity
public class Morador extends Usuario {

    // O "extends Usuario" traz tudo (nome, email, etc) para cá automaticamente
    private LocalDate dataCadastro;

}