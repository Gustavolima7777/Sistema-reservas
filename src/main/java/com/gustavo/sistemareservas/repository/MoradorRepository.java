package com.gustavo.sistemareservas.repository;

import com.gustavo.sistemareservas.model.Morador;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MoradorRepository extends JpaRepository<Morador, Long> {

    // A IDE precisa enxergar essa linha exata aqui dentro!
    Morador findByEmailAndSenha(String email, String senha);

}