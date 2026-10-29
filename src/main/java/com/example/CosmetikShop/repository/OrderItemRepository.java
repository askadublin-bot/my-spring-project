package com.example.CosmetikShop.repository;

import com.example.CosmetikShop.models.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {

}