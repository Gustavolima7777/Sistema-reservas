package com.gustavo.sistemareservas.repository;

import com.gustavo.sistemareservas.model.Reserva;
import com.gustavo.sistemareservas.model.Morador;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.List;

public interface ReservasRepository extends JpaRepository<Reserva, Long> {
    List<Reserva> findByMorador(Morador morador);
    boolean existsByEspacoAndDataReserva(com.gustavo.sistemareservas.model.Espaco espaco, LocalDate dataReserva);
    boolean existsByEspacoAndDataReservaAndIdNot(com.gustavo.sistemareservas.model.Espaco espaco, LocalDate dataReserva, Long id);

    // Método para calcular os horários livres
    List<Reserva> findByEspacoIdAndDataReserva(Long espacoId, LocalDate dataReserva);

    // Métodos para filtro e relatório entre datas
    List<Reserva> findByDataReservaBetween(LocalDate dataInicio, LocalDate dataFim);
    List<Reserva> findByMoradorAndDataReservaBetween(Morador morador, LocalDate dataInicio, LocalDate dataFim);
}