package com.bakery.forecaster.controller.ui;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class PageController {

    @GetMapping("/")
    public String homePage(Model model) {

        model.addAttribute("message", "Добро пожаловать в систему прогнозирования!");
        return "index";
    }

    @GetMapping("/login")
    public String showLoginPage() {
        return "login"; // Возвращаем имя шаблона login.html
    }
}