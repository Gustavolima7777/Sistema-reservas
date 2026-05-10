package com.gustavo.sistemareservas.model;

import jakarta.persistence.*;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat; // Import obrigatório para a formatação
import java.time.LocalDate;
import java.time.LocalTime;

@Data
@Entity
public class Reserva {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // O Spring agora sabe exatamente como ler a data que vem do HTML
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate dataReserva;

    // O Spring agora sabe exatamente como ler as horas
    @DateTimeFormat(pattern = "HH:mm")
    private LocalTime horarioInicio;

    @DateTimeFormat(pattern = "HH:mm")
    private LocalTime horarioFim;

    @Enumerated(EnumType.STRING)
    private StatusReservas status;

    @ManyToOne
    @JoinColumn(name = "morador_id")
    private Morador morador;

    @ManyToOne
    @JoinColumn(name = "espaco_id")
    private Espaco espaco;
}