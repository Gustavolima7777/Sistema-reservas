package com.gustavo.sistemareservas.controller;

import com.gustavo.sistemareservas.model.Morador;
import com.gustavo.sistemareservas.repository.MoradorRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;

import java.time.LocalDate;

@Controller
public class MoradorController {

    private final MoradorRepository repository;

    public MoradorController(MoradorRepository repository) {
        this.repository = repository;
    }

    // Abre a tela de cadastro
    @GetMapping("/moradores/novo")
    public String mostrarTelaCadastro(Model model) {
        model.addAttribute("morador", new Morador());
        return "cadastrar-morador";
    }

    // Recebe os dados da tela e salva no banco
    @PostMapping("/moradores/salvar")
    public String salvarNoBanco(Morador morador) {
        // Preenche a data de cadastro automaticamente com o dia de hoje
        morador.setDataCadastro(LocalDate.now());
        repository.save(morador);
        return "redirect:/moradores/novo";
    }
}