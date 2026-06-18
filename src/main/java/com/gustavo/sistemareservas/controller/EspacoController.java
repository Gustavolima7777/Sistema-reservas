package com.gustavo.sistemareservas.controller;

import com.gustavo.sistemareservas.model.Espaco;
import com.gustavo.sistemareservas.repository.EspacoRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

import java.util.List;

@Controller
public class EspacoController {

    private final EspacoRepository repository;

    public EspacoController(EspacoRepository repository) {
        this.repository = repository;
    }

    @GetMapping("/espacos")
    public String listarEspacos(Model model) {
        // Usa o método que criamos no Repository para listar apenas os ativos e ordenados
        List<Espaco> espacos = repository.findByAtivoTrueOrderByNomeAsc();
        model.addAttribute("espacos", espacos);
        return "listar-espacos";
    }

    @GetMapping("/espacos/novo")
    public String mostrarTelaDeCadastro(Model model) {
        model.addAttribute("espaco", new Espaco());
        return "cadastrar-espaco";
    }

    @GetMapping("/espacos/editar/{id}")
    public String editarEspaco(@PathVariable Long id, Model model) {
        Espaco espaco = repository.findById(id).orElse(null);
        if (espaco != null) {
            model.addAttribute("espaco", espaco);
            return "cadastrar-espaco";
        }
        return "redirect:/espacos";
    }

    @PostMapping("/espacos/salvar")
    public String salvarNoBanco(Espaco espaco) {
        // O Spring entende que se o ID vier preenchido, é um UPDATE; se vier nulo, é um INSERT
        repository.save(espaco);
        return "redirect:/espacos";
    }

    @GetMapping("/espacos/deletar/{id}")
    public String deletarEspaco(@PathVariable Long id) {
        Espaco espaco = repository.findById(id).orElse(null);
        if (espaco != null) {
            // SOFT DELETE: Apenas desativamos o registro para manter o histórico
            espaco.setAtivo(false);
            repository.save(espaco);
        }
        return "redirect:/espacos";
    }
}