package com.gustavo.sistemareservas.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalTime;

@Data
@Entity
public class Reservas {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private LocalDate dataReserva;
    private LocalTime horarioInicio;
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