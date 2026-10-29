package com.example.CosmetikShop.controllers;

import com.example.CosmetikShop.models.CartItem;
import com.example.CosmetikShop.models.Order;
import com.example.CosmetikShop.models.OrderItem;
import com.example.CosmetikShop.models.User;
import com.example.CosmetikShop.repository.CartItemRepository;
import com.example.CosmetikShop.repository.OrderItemRepository;
import com.example.CosmetikShop.repository.OrderRepository;
import com.example.CosmetikShop.repository.UserRepository;

import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.math.BigDecimal;
import java.util.List;

@Controller
public class OrderController {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private OrderItemRepository orderItemRepository;

    @Autowired
    private CartItemRepository cartItemRepository;

    @Autowired
    private UserRepository userRepository;

    // ОФОРМЛЕНИЕ ЗАКАЗА
    @GetMapping("/cart/checkout")
    public String checkout(HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            return "redirect:/login";
        }

        User user = userRepository.findById(userId).orElse(null);
        if (user == null) {
            return "redirect:/login";
        }

        // -> получаем корзину пользователя
        List<CartItem> cartItems = cartItemRepository.findAllByUser(user);
        if (cartItems.isEmpty()) {
            return "redirect:/cart";
        }

        // -> сначала считаем сумму заказа
        BigDecimal total = BigDecimal.ZERO;
        for (CartItem item : cartItems) {
            total = total.add(
                    item.getProduct().getPrice()
                            .multiply(BigDecimal.valueOf(item.getQuantity()))
            );
        }

        // -> создаём заказ сразу с суммой
        Order order = new Order();
        order.setUser(user);
        order.setStatus("NEW");
        order.setTotal(total);
        orderRepository.save(order);

        // -> переносим товары из корзины в заказ
        for (CartItem item : cartItems) {
            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(order);
            orderItem.setProduct(item.getProduct());
            orderItem.setQuantity(item.getQuantity());
            orderItem.setPrice(item.getProduct().getPrice());
            orderItemRepository.save(orderItem);
        }

        // -> очищаем корзину
        cartItemRepository.deleteAll(cartItems);

        return "redirect:/order/last/" + order.getId();
    }

    //  СТРАНИЦА ТЕКУЩЕГО ЗАКАЗА
    @GetMapping("/order/last/{id}")
    public String lastOrder(@PathVariable Long id, Model model, HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            return "redirect:/login";
        }

        User user = userRepository.findById(userId).orElse(null);
        Order order = orderRepository.findByIdWithItems(id);

        if (user == null || order == null || !order.getUser().getId().equals(user.getId())) {
            return "redirect:/cart";
        }

        model.addAttribute("order", order);
        return "currentOrder";
    }

    //  СПИСОК ЗАКАЗОВ
    @GetMapping("/orders")
    public String orders(Model model, HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            return "redirect:/login";
        }

        User user = userRepository.findById(userId).orElse(null);
        if (user == null) {
            return "redirect:/login";
        }

        List<Order> orders = orderRepository.findAllByUser(user);
        model.addAttribute("orders", orders);
        return "orders";
    }
}