package com.example.todo.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

import com.example.todo.entity.User;
import com.example.todo.service.UserService;

@Controller
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    // ユーザー登録画面を表示
    @GetMapping("/register")
    public String showRegisterForm(Model model) {
        model.addAttribute("user", new User());
        return "register";
    }

    // ユーザー登録処理
    @PostMapping("/register")
    public String register(@ModelAttribute User user) {

        userService.register(user);

        return "redirect:/login";
    }
    
    @GetMapping("/login")
    public String login() {
        return "login";
    }
}