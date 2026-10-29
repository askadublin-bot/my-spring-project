package com.example.CosmetikShop.controllers;

import com.example.CosmetikShop.models.CartItem;
import com.example.CosmetikShop.models.Order;
import com.example.CosmetikShop.models.OrderItem;
import com.example.CosmetikShop.models.Product;
import com.example.CosmetikShop.models.User;

import com.example.CosmetikShop.repository.CartItemRepository;
import com.example.CosmetikShop.repository.OrderItemRepository;
import com.example.CosmetikShop.repository.OrderRepository;
import com.example.CosmetikShop.repository.UserRepository;

import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import com.example.CosmetikShop.models.*;
import com.example.CosmetikShop.repository.*;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.PostMapping;


@Controller
public class UserController {

    @Autowired
    private UserRepository userRepository;
    @Autowired
    private ProductRepository productRepository;


    //  страница регистрации
    @GetMapping("/registerUser")
    public String registerPage() {
        return "registerUser";
    }



    @PostMapping("/registerUser")
    public String register(User user, HttpSession session) {
        if (user.getUsername() == null ||
                user.getUsername().trim().isEmpty() ||
                user.getPassword() == null ||
                user.getPassword().trim().isEmpty()) {

            return "redirect:/registerUser?empty";
        }
        User existingUser =
                userRepository.findByUsername(user.getUsername());

        if (existingUser != null) {
            return "redirect:/registerUser?error";
        } // existingUser != null =  ищет пользователь найден в БД тру (если нашел) SELECT * FROM users WHERE username = 'Anna';

        userRepository.save(user);

        session.setAttribute("userId", user.getId());
        session.setAttribute("username", user.getUsername());

        return "redirect:/";
    }

    @GetMapping("/listUsers")
    public String users(Model model) {

        model.addAttribute("listUsers", userRepository.findAll());

        return "listUsers";
    }

    @GetMapping("/authorUser")
    public String authorUser() {
        return "authorUser";
    }

    @PostMapping("/authorUser")
    public String loginUser(String username,
                            String password,
                            HttpSession session) {


        User user = userRepository.findByUsername(username);

        if (username == null || username.trim().isEmpty()
                || password == null || password.trim().isEmpty()) {

            return "redirect:/authorUser?empty";
        }
        if (user == null) {
            return "redirect:/authorUser?notfound";
        }

        if (!user.getPassword().equals(password)) {
            return "redirect:/authorUser?error";
        }

            session.setAttribute("userId", user.getId());
        session.setAttribute("username", user.getUsername());

        return "redirect:/";
    }
    // добавила для выхода из сессии и логина покупателя
    @GetMapping("/logoutCart")
    public String logoutUser(HttpSession session) {
        session.invalidate();
        return "redirect:/";
    }
}