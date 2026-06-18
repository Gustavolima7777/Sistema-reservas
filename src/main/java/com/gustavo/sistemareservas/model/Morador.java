package com.gustavo.sistemareservas.model;

import jakarta.persistence.Entity;
import jakarta.persistence.PrePersist;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = true)
@Entity
public class Morador extends Usuario {

    // A unidade é essencial para a ordenação solicitada pela professora
    private String unidade;

    private LocalDate dataCadastro;

    // Soft Delete: Campo para controlar se o morador está ativo ou "deletado"
    private boolean ativo = true;

    // Método automático para preencher a data de cadastro ao salvar pela primeira vez
    @PrePersist
    protected void onCreate() {
        this.dataCadastro = LocalDate.now();
    }
}