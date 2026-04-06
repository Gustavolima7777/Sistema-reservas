package com.gustavo.sistemareservas.repository;

import com.gustavo.sistemareservas.model.Morador;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MoradorRepository extends JpaRepository<Morador, Long> {
}