package com.gustavo.sistemareservas.controller;

import com.gustavo.sistemareservas.model.Morador;
import com.gustavo.sistemareservas.repository.MoradorRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class MoradorController {

    @Autowired
    private MoradorRepository moradorRepository;

    @GetMapping("/moradores")
    public String listarMoradores(Model model) {
        model.addAttribute("listaMoradores", moradorRepository.findByAtivoTrueOrderByNomeAscUnidadeAsc());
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
        if (morador != null && morador.isAtivo()) {
            model.addAttribute("morador", morador);
            return "cadastrar-morador";
        }
        return "redirect:/moradores";
    }

    @PostMapping("/moradores/salvar")
    public String salvarMorador(Morador morador, RedirectAttributes redirect) {
        // Validação de e-mail único apenas para NOVOS cadastros
        if (morador.getId() == null && moradorRepository.existsByEmail(morador.getEmail())) {
            redirect.addFlashAttribute("erro", "Erro: Este e-mail já está em uso!");
            return "redirect:/moradores/novo";
        }

        moradorRepository.save(morador);
        return "redirect:/moradores";
    }

    @GetMapping("/moradores/deletar/{id}")
    public String deletarMorador(@PathVariable Long id) {
        Morador morador = moradorRepository.findById(id).orElse(null);
        if (morador != null) {
            // SOFT DELETE solicitado pela professora
            morador.setAtivo(false);
            moradorRepository.save(morador);
        }
        return "redirect:/moradores";
    }

    // --- NOVA FUNCIONALIDADE: PRIVACIDADE DO MORADOR (ALTERAR SENHA) ---

    @GetMapping("/perfil/senha")
    public String telaAlterarSenha(Model model, HttpSession session) {
        Morador moradorLogado = (Morador) session.getAttribute("moradorAtivo");
        if (moradorLogado == null) return "redirect:/";

        model.addAttribute("morador", moradorLogado);
        return "alterar-senha";
    }

    @PostMapping("/perfil/senha/salvar")
    public String salvarNovaSenha(String novaSenha, HttpSession session, RedirectAttributes redirect) {
        Morador moradorLogado = (Morador) session.getAttribute("moradorAtivo");

        if (moradorLogado != null && novaSenha != null && !novaSenha.isEmpty()) {
            moradorLogado.setSenha(novaSenha);
            moradorRepository.save(moradorLogado);
            session.setAttribute("moradorAtivo", moradorLogado);
            redirect.addFlashAttribute("sucesso", "Senha alterada com sucesso!");
        }

        return "redirect:/painel";
    }
}