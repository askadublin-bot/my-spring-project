package com.example.CosmetikShop.controllers;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class AdminController {
    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }


    //admin защита
    @GetMapping("/admin")
    public String admin(HttpSession session) {

        Boolean admin = (Boolean) session.getAttribute("admin");

        if (admin == null || !admin) {
            return "redirect:/login";
        }

        return "admin";
    }

    @PostMapping("/login")
    public String login(String username, String password, HttpSession session) {

        if (username.equals("admin") && password.equals("4321")) {
            session.setAttribute("admin", true);
            return "redirect:/correct/correct";
        }

        return "redirect:/login?error=true";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }
}
