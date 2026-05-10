package com.gustavo.sistemareservas.controller;

import com.gustavo.sistemareservas.model.Morador;
import com.gustavo.sistemareservas.model.Reserva;
import com.gustavo.sistemareservas.repository.MoradorRepository;
import com.gustavo.sistemareservas.repository.ReservasRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

import java.util.List;

@Controller
public class MoradorController {

    @Autowired
    private MoradorRepository moradorRepository;

    @Autowired
    private ReservasRepository reservasRepository; // Injetado para limpar as reservas antes de deletar

    @GetMapping("/moradores")
    public String listarMoradores(Model model) {
        model.addAttribute("listaMoradores", moradorRepository.findAll());
        return "listar-moradores";
    }

    @GetMapping("/moradores/novo")
    public String telaNovoMorador(Model model) {
        model.addAttribute("morador", new Morador());
        return "cadastrar-morador";
    }

    @GetMapping("/moradores/editar/{id}")
    public String editarMorador(@PathVariable Long id, Model model) {
        Morador morador = moradorRepository.findById(id).orElse(null);
        if (morador != null) {
            model.addAttribute("morador", morador);
            return "cadastrar-morador";
        }
        return "redirect:/moradores";
    }

    @PostMapping("/moradores/salvar")
    public String salvarMorador(Morador morador) {
        moradorRepository.save(morador);
        return "redirect:/moradores";
    }

    @GetMapping("/moradores/deletar/{id}")
    public String deletarMorador(@PathVariable Long id) {
        Morador morador = moradorRepository.findById(id).orElse(null);

        if (morador != null) {
            // Busca as reservas, apaga elas, e só depois apaga o morador!
            List<Reserva> reservasDoMorador = reservasRepository.findByMorador(morador);
            reservasRepository.deleteAll(reservasDoMorador);
            moradorRepository.delete(morador);
        }

        return "redirect:/moradores";
    }
}