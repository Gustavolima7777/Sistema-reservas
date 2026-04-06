package com.gustavo.sistemareservas.controller;

import com.gustavo.sistemareservas.model.Espaco;
import com.gustavo.sistemareservas.repository.EspacoRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;

import java.util.List;

@Controller
public class EspacoController {

    private final EspacoRepository repository;

    public EspacoController(EspacoRepository repository) {
        this.repository = repository;
    }

    @GetMapping("/espacos/novo")
    public String mostrarTelaDeCadastro(Model model) {
        model.addAttribute("espaco", new Espaco());
        return "cadastrar-espaco";
    }

    @PostMapping("/espacos/salvar")
    public String salvarNoBanco(Espaco espaco) {
        repository.save(espaco);
        return "redirect:/espacos/novo";
    }


    @GetMapping("/espacos")
    public String listarEspacos(Model model) {
        // Busca todos os espaços no banco
        List<Espaco> espacos = repository.findAll();
        // Manda a lista para a tela HTML
        model.addAttribute("listaEspacos", espacos);
        return "listar-espacos";
    }
}