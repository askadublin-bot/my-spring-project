package com.example.CosmetikShop.controllers;

import com.example.CosmetikShop.models.CartItem;
import com.example.CosmetikShop.models.User;
import com.example.CosmetikShop.repository.CartItemRepository;
import com.example.CosmetikShop.repository.UserRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

// центральное место типа метода, которое поставляет общие данные для всех HTML-шаблонов
// @ControllerAdvice
//    public class GlobalData {



@ControllerAdvice
public class GlobalData {

    private final UserRepository userRepository;
    private final CartItemRepository cartItemRepository;

    public GlobalData(UserRepository userRepository,
                      CartItemRepository cartItemRepository) {
        this.userRepository = userRepository;
        this.cartItemRepository = cartItemRepository;
    }

    @ModelAttribute("cartCount")
    public int cartCount(HttpSession session) {

        Long userId = (Long) session.getAttribute("userId");

        if (userId == null) {
            return 0;
        }

        User user = userRepository.findById(userId).orElse(null);

        if (user == null) {
            return 0;
        }

        return cartItemRepository.findAllByUser(user)
                .stream()
                .mapToInt(CartItem::getQuantity)
                .sum();
    }
}