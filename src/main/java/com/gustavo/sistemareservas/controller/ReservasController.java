package com.gustavo.sistemareservas.controller;

import com.gustavo.sistemareservas.model.Reserva;
import com.gustavo.sistemareservas.model.StatusReservas;
import com.gustavo.sistemareservas.model.Morador; // <-- Importante para a regra de privacidade
import com.gustavo.sistemareservas.repository.EspacoRepository;
import com.gustavo.sistemareservas.repository.MoradorRepository;
import com.gustavo.sistemareservas.repository.ReservasRepository;
import jakarta.servlet.http.HttpSession; // <-- Importante para ler o crachá
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PathVariable;

@Controller
public class ReservasController {

    @Autowired
    private ReservasRepository reservasRepository;

    @Autowired
    private MoradorRepository moradorRepository;

    @Autowired
    private EspacoRepository espacoRepository;

    // --- ROTA ATUALIZADA: LISTAR COM PRIVACIDADE (SÍNDICO x MORADOR) ---
    @GetMapping("/reservas")
    public String listarReservas(Model model, HttpSession session) {

        // 1. Pega o tipo de crachá de quem está acessando
        String tipoUsuario = (String) session.getAttribute("tipoUsuario");

        // 2. Proteção extra: Se não tiver crachá (não logou), chuta para o login
        if (tipoUsuario == null) {
            return "redirect:/";
        }

        // 3. Regra de Negócio: O que ele pode ver?
        if ("SINDICO".equals(tipoUsuario)) {
            // Se for o Chefe, vê TODAS as reservas do condomínio
            model.addAttribute("reservas", reservasRepository.findAll());
        }
        else if ("MORADOR".equals(tipoUsuario)) {
            // Se for Morador, pegamos quem ele é na sessão...
            Morador moradorLogado = (Morador) session.getAttribute("moradorAtivo");
            // ... e mandamos o banco buscar APENAS as reservas dele!
            model.addAttribute("reservas", reservasRepository.findByMorador(moradorLogado));
        }

        return "listar-reservas";
    }

    @GetMapping("/reservas/nova")
    public String telaNovaReserva(Model model) {
        model.addAttribute("reserva", new Reserva());
        model.addAttribute("listaMoradores", moradorRepository.findAll());
        model.addAttribute("listaEspacos", espacoRepository.findAll());
        return "cadastrar-reserva";
    }

    // --- NOVA ROTA: O BOTÃO EDITAR ---
    @GetMapping("/reservas/editar/{id}")
    public String editarReserva(@PathVariable Long id, Model model) {
        Reserva reserva = reservasRepository.findById(id).orElse(null);
        if (reserva != null) {
            model.addAttribute("reserva", reserva); // Manda a reserva já preenchida
            model.addAttribute("listaMoradores", moradorRepository.findAll());
            model.addAttribute("listaEspacos", espacoRepository.findAll());
            return "cadastrar-reserva"; // Reaproveita a tela HTML
        }
        return "redirect:/reservas";
    }

    // --- ROTA ATUALIZADA: SALVAR (Criação e Edição) ---
    @PostMapping("/reservas/salvar")
    public String salvarReserva(Reserva reserva, Model model) {

        boolean jaExiste = false;

        // Se não tem ID, é uma NOVA reserva. Se tem ID, é EDIÇÃO.
        if (reserva.getId() == null) {
            jaExiste = reservasRepository.existsByEspacoAndDataReserva(reserva.getEspaco(), reserva.getDataReserva());
        } else {
            jaExiste = reservasRepository.existsByEspacoAndDataReservaAndIdNot(reserva.getEspaco(), reserva.getDataReserva(), reserva.getId());
        }

        if (jaExiste) {
            model.addAttribute("erro", "Ops! Este espaço já está reservado para esta data.");
            model.addAttribute("listaMoradores", moradorRepository.findAll());
            model.addAttribute("listaEspacos", espacoRepository.findAll());
            return "cadastrar-reserva";
        }

        // Mantém o status original se for uma edição, ou cria como PENDENTE se for nova
        if (reserva.getId() == null) {
            reserva.setStatus(StatusReservas.PENDENTE);
        } else {
            Reserva reservaAntiga = reservasRepository.findById(reserva.getId()).orElse(null);
            if (reservaAntiga != null) {
                reserva.setStatus(reservaAntiga.getStatus());
            }
        }

        reservasRepository.save(reserva);
        return "redirect:/reservas"; // Redireciona para a lista para ver o resultado!
    }

    @GetMapping("/reservas/confirmar/{id}")
    public String confirmarReserva(@PathVariable Long id) {
        Reserva reserva = reservasRepository.findById(id).orElse(null);
        if (reserva != null) {
            reserva.setStatus(StatusReservas.CONFIRMADO);
            reservasRepository.save(reserva);
        }
        return "redirect:/reservas";
    }

    @GetMapping("/reservas/cancelar/{id}")
    public String cancelarReserva(@PathVariable Long id) {
        Reserva reserva = reservasRepository.findById(id).orElse(null);
        if (reserva != null) {
            reserva.setStatus(StatusReservas.CANCELADO);
            reservasRepository.save(reserva);
        }
        return "redirect:/reservas";
    }

    @GetMapping("/reservas/deletar/{id}")
    public String deletarReserva(@PathVariable Long id) {
        reservasRepository.deleteById(id);
        return "redirect:/reservas";
    }
}