package com.gustavo.sistemareservas.controller;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    // As rotas de "/", "/login" e "/sair" foram apagadas daqui,
    // pois agora o LoginController é o único responsável por elas!

    @GetMapping("/painel")
    public String telaPainel(HttpSession session) {

        // Proteção extra de segurança:
        // Se alguém tentar digitar /painel direto na URL sem ter logado,
        // o sistema percebe que não tem crachá e chuta de volta para o Login.
        if (session.getAttribute("tipoUsuario") == null) {
            return "redirect:/";
        }

        // Se tem crachá, deixa abrir o painel normalmente!
        return "index";
    }
}