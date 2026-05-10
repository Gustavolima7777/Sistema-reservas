package com.gustavo.sistemareservas.controller;

import com.gustavo.sistemareservas.model.Morador;
import com.gustavo.sistemareservas.repository.MoradorRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class LoginController {

    @Autowired
    private MoradorRepository moradorRepository;

    // 1. Rota para abrir a tela de login (Tela inicial do sistema)
    @GetMapping("/")
    public String telaLogin() {
        return "login";
    }

    // 2. Rota que processa o botão "Entrar" do formulário
    @PostMapping("/fazer-login")
    public String efetuarLogin(@RequestParam String email, @RequestParam String senha, HttpSession session, Model model) {

        // É o Síndico? (Acesso Master)
        if ("admin@sindico.com".equals(email) && "admin123".equals(senha)) {
            session.setAttribute("tipoUsuario", "SINDICO");
            return "redirect:/painel";
        }

        // Não é o Síndico. Vamos procurar no banco se é um Morador
        Morador moradorLogado = moradorRepository.findByEmailAndSenha(email, senha);

        if (moradorLogado != null) {
            // Achou! Guarda os dados na Sessão (Crachá)
            session.setAttribute("tipoUsuario", "MORADOR");
            session.setAttribute("moradorAtivo", moradorLogado);
            return "redirect:/painel";
        }

        // Se chegou aqui, a senha ou o email estão errados
        model.addAttribute("erro", "E-mail ou senha incorretos! Tente novamente.");
        return "login"; // Devolve para a tela mostrando o erro
    }

    // 3. Rota para o botão "Sair do Sistema" (CORRIGIDO PARA BATER COM O MENU HTML)
    @GetMapping("/logout")
    public String fazerLogout(HttpSession session) {
        session.invalidate(); // Rasga o crachá (destrói a sessão)
        return "redirect:/"; // Manda de volta para o login
    }
}