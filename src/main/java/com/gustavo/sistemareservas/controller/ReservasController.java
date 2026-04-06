package com.gustavo.sistemareservas.controller;

import com.gustavo.sistemareservas.model.Reservas;
import com.gustavo.sistemareservas.model.StatusReservas;
import com.gustavo.sistemareservas.repository.EspacoRepository;
import com.gustavo.sistemareservas.repository.MoradorRepository;
import com.gustavo.sistemareservas.repository.ReservasRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

import java.util.List;

@Controller
public class ReservasController {

    private final ReservasRepository reservasRepository;
    private final MoradorRepository moradorRepository;
    private final EspacoRepository espacoRepository;

    public ReservasController(ReservasRepository reservasRepository,
                              MoradorRepository moradorRepository,
                              EspacoRepository espacoRepository) {
        this.reservasRepository = reservasRepository;
        this.moradorRepository = moradorRepository;
        this.espacoRepository = espacoRepository;
    }

    //  TELA DE NOVA RESERVA
    // Busca as listas de moradores e espaços para preencher os menus de seleção (dropdowns)
    @GetMapping("/reservas/nova")
    public String mostrarTelaReserva(Model model) {
        model.addAttribute("reserva", new Reservas());
        model.addAttribute("listaMoradores", moradorRepository.findAll());
        model.addAttribute("listaEspacos", espacoRepository.findAll());
        return "cadastrar-reserva";
    }

    // SALVAR RESERVA
    // Define o status inicial como PENDENTE antes de gravar no banco de dados
    @PostMapping("/reservas/salvar")
    public String salvarReserva(Reservas reserva) {
        reserva.setStatus(StatusReservas.PENDENTE);
        reservasRepository.save(reserva);
        return "redirect:/reservas";
    }

    //  LISTAR TODAS AS RESERVAS (Visão do Síndico)
    // Mostra todas as solicitações feitas pelos moradores
    @GetMapping("/reservas")
    public String listarReservas(Model model) {
        List<Reservas> todasReservas = reservasRepository.findAll();
        model.addAttribute("listaReservas", todasReservas);
        return "listar-reservas";
    }

    //  MÉTODO ÚNICO: GERENCIAR RESERVA
    // Este método substitui os antigos 'confirmar' e 'cancelar'.
    // Ele recebe o ID e a ação (ex: CONFIRMADO ou CANCELADO) direto pela URL.
    @GetMapping("/reservas/gerenciar/{id}/{status}")
    public String gerenciarReserva(@PathVariable("id") Long id, @PathVariable("status") String status) {
        // Tenta encontrar a reserva no banco de dados
        Reservas reserva = reservasRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Reserva inválida: " + id));

        // Converte o texto recebido (ex: "confirmado") para o valor correspondente no Enum StatusReservas
        reserva.setStatus(StatusReservas.valueOf(status.toUpperCase()));

        // Salva a alteração de status
        reservasRepository.save(reserva);

        // Retorna para a página de listagem atualizada
        return "redirect:/reservas";
    }
}