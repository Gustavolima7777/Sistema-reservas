package com.gustavo.sistemareservas.repository;

import com.gustavo.sistemareservas.model.Espaco;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface EspacoRepository extends JpaRepository<Espaco, Long> {

    // Busca apenas espaços ativos e ordena por nome (A-Z)
    List<Espaco> findByAtivoTrueOrderByNomeAsc();
}