package br.com.oficina.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Em produção o front-end Vue é servido pelo próprio Spring Boot (pasta static).
 * O Vue Router usa createWebHistory, então ao recarregar /clientes, por exemplo,
 * o navegador pede essa URL ao servidor: aqui devolvemos o index.html e o Vue
 * Router assume a rota. Manter a lista igual às rotas de frontend/src/router.
 */
@Controller
public class SpaController {

    @GetMapping({
            "/login",
            "/agendamentos",
            "/ordens-servico",
            "/clientes",
            "/servicos",
            "/produtos",
            "/pagamentos",
            "/gastos",
            "/relatorios",
            "/funcionarios"
    })
    public String telaDoVue() {
        return "forward:/index.html";
    }
}
