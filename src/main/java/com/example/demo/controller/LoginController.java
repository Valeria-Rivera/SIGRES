package com.example.demo.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class LoginController {

    // MOSTRAR PANTALLA DE INICIO DE SESION
    @GetMapping("/login")
    public String mostrarLogin() {
        return "login";
    }
}