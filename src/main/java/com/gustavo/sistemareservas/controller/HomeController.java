package com.gustavo.sistemareservas.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    @GetMapping("/")
    public String home() {
        // Isso aqui diz ao Spring para abrir o arquivo index.html da pasta templates
        return "index";
    }
}