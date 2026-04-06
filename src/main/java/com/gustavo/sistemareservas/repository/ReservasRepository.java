package com.gustavo.sistemareservas.repository;

import com.gustavo.sistemareservas.model.Reservas;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReservasRepository extends JpaRepository<Reservas, Long> {
}