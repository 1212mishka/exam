package com.mytickets.ticketshop.controller;

import com.mytickets.ticketshop.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/auth")
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/register")
    public String registerForm(Model model) {
        return "register";
    }

    @PostMapping("/register")
    public String register(@RequestParam String username,
                           @RequestParam String email,
                           @RequestParam String password,
                           Model model) {
        String result = userService.registerUser(username, email, password);

        if (result.equals("Регистрация прошла успешно!")) {
            return "redirect:/success"; // на success
        }

        model.addAttribute("message", result); //  ошибка
        return "register";

    }

    @GetMapping("/adminlogin")
    public String adminLogin() {
        return "adminlogin";
    }

    @GetMapping("/login")
    public String loginForm() {
        return "login";
    }
}
