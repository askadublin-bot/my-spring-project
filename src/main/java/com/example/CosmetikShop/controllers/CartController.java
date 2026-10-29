package com.example.CosmetikShop.controllers;

import com.example.CosmetikShop.models.CartItem;
import com.example.CosmetikShop.models.Product;
import com.example.CosmetikShop.models.User;
import com.example.CosmetikShop.repository.CartItemRepository;
import com.example.CosmetikShop.repository.ProductRepository;
import com.example.CosmetikShop.repository.UserRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;


import java.math.BigDecimal;
import java.util.List;

@Controller
public class CartController {

    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;


    public CartController(CartItemRepository cartItemRepository,
                          ProductRepository productRepository,
                          UserRepository userRepository) {
            this.cartItemRepository = cartItemRepository;
            this.productRepository = productRepository;
            this.userRepository = userRepository;
    }


    @GetMapping("/cart/add/{id}")
    public String addToCart(@PathVariable Long id , HttpSession session) {

        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {                         // НОВОЕ
            return "redirect:/authorUser";  // НОВОЕ
        }                                             // НОВОЕ

        User user = userRepository.findById(userId).orElse(null);
        Product product = productRepository.findById(id).orElse(null);
        if (user == null || product == null) {
            return "redirect:/products";
        }
        CartItem item = cartItemRepository.findByUserAndProduct(user, product);
        if (item != null) {
            // если уже есть → увеличиваем
            item.setQuantity(item.getQuantity() + 1);
        } else {
            // ➕ если нет → создаём
            item = new CartItem();
            item.setUser(user);
            item.setProduct(product);
            item.setQuantity(1);
        }
        cartItemRepository.save(item);

        return "redirect:/cart";
    }

    // 🛒 открыть корзину
    @GetMapping("/cart")
    public String cart(Model model , HttpSession session) {

        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            return "redirect:/authorUser";   // если нет пользоват на  адрес входа
        }

        User user = userRepository.findById(userId).orElse(null);
        List<CartItem> items = cartItemRepository.findAllByUser(user);
        BigDecimal total = items.stream()
                .map(i -> i.getProduct().getPrice()
                        .multiply(BigDecimal.valueOf(i.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        model.addAttribute("items", items);
        model.addAttribute("total", total);
        return "cart";
    }
    // + увеличить
    @GetMapping("/cart/increase/{id}")
    public String increase(@PathVariable Long id) {

        CartItem item = cartItemRepository.findById(id).orElse(null);
        if (item != null) {
            item.setQuantity(item.getQuantity() + 1);
            cartItemRepository.save(item);

        }
        return "redirect:/cart";

    }
    // - уменьшить
    @GetMapping("/cart/decrease/{id}")
    public String decrease(@PathVariable Long id) {
        CartItem item = cartItemRepository.findById(id).orElse(null);
        if (item != null && item.getQuantity() > 1) {
            item.setQuantity(item.getQuantity() - 1);
            cartItemRepository.save(item);
        }
        return "redirect:/cart";
    }
    //удаление
    @GetMapping("/cart/delete/{id}")
    public String delete(@PathVariable Long id) {
        cartItemRepository.deleteById(id);
        return "redirect:/cart";
    }


    //  ОФОРМИТЬ ЗАКАЗ


}