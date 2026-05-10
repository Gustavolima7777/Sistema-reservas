package com.gustavo.sistemareservas.repository;

import com.gustavo.sistemareservas.model.Reserva;
import com.gustavo.sistemareservas.model.Espaco;
import com.gustavo.sistemareservas.model.Morador; // <-- Pode precisar importar isso!
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.List;

public interface ReservasRepository extends JpaRepository<Reserva, Long> {

    boolean existsByEspacoAndDataReserva(Espaco espaco, LocalDate dataReserva);

    boolean existsByEspacoAndDataReservaAndIdNot(Espaco espaco, LocalDate dataReserva, Long id);

    // --- O PODER NOVO: Buscar lista de reservas de um único morador ---
    List<Reserva> findByMorador(Morador morador);
}