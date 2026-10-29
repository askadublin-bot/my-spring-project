package com.example.CosmetikShop.repository;

import com.example.CosmetikShop.models.CartItem;
import com.example.CosmetikShop.models.Product;
import com.example.CosmetikShop.models.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CartItemRepository extends JpaRepository<CartItem, Long> {

    CartItem findByUserAndProduct(User user, Product product); // добавила для исключ дублирования  товаров
    List<CartItem> findAllByUser(User user);


}

