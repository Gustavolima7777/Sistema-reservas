package com.gustavo.sistemareservas.repository;

import com.gustavo.sistemareservas.model.Morador;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface MoradorRepository extends JpaRepository<Morador, Long> {

    // 1. LISTAGEM ORDENADA E FILTRADA (Apenas ativos, Nome A-Z e Unidade)
    List<Morador> findByAtivoTrueOrderByNomeAscUnidadeAsc();

    // 2. VALIDAÇÃO DE E-MAIL ÚNICO
    boolean existsByEmail(String email);

    // Login funcional
    Morador findByEmailAndSenha(String email, String senha);
}