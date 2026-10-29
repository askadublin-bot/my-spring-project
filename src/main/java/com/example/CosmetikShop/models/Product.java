package com.example.CosmetikShop.models;


import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Date;

@Entity

@Table(name = "products")
public class Product {



    public enum Category {
        SKINCARE, MAKEUP, PERFUME, HAIRCARE
    }
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;
    private String name;
    private String description;
    private BigDecimal price;
    private String imageUrl;
    private Category category;  // Используем enum вместо строки
    private String brand;
    private String volume;
    private Integer inStock;
    private Date createdAt;
    private Date updatedAt;
    private Integer amount;
    private Integer salesCount;

    public Product (Long id, String name, String description, BigDecimal price, String imageUrl, Category category,
                    String brand, String volume, Integer inStock, Date createdAt, Date updatedAt, Integer amount, Integer salesCount) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.price = price;
        this.imageUrl = imageUrl;
        this.category = category;
        this.brand = brand;
        this.volume = volume;
        this.inStock = inStock;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.amount = amount;
        this.salesCount = salesCount;
    }

    // Конструктор по умолчанию
    public Product() {
        // Не обязательно что-то добавлять, если конструктор по умолчанию
        // просто инициализирует объект
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public Category getCategory() {
        return category;
    }

    public void setCategory(Category category) {
        this.category = category;
    }

    public String getBrand() {
        return brand;
    }

    public void setBrand(String brand) {
        this.brand = brand;
    }

    public String getVolume() {
        return volume;
    }

    public void setVolume(String volume) {
        this.volume = volume;
    }

    public Integer getInStock() {
        return inStock;
    }

    public void setInStock(Integer inStock) {
        this.inStock = inStock;
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }

    public Date getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Date updatedAt) {
        this.updatedAt = updatedAt;
    }

    public Integer getAmount() {
        return amount;
    }

    public void setAmount(Integer amount) {
        this.amount = amount;
    }

    public Integer getSalesCount() {
        return salesCount;
    }

    public void setSalesCount(Integer salesCount) {
        this.salesCount = salesCount;
    }
}


// геттеры и сеттеры


// id: Идентификатор продукта. Это поле является PRIMARY KEY и автоинкрементируется.
//name: Название продукта.
//description: Описание продукта.
//price: Цена продукта, с двумя знаками после запятой.
//image_url: Ссылка на изображение продукта.
//category_id: Идентификатор категории, к которой относится продукт. Это поле связано с таблицей categories.
//brand: Бренд продукта.
//volume: Объем (например, для жидкостей или кремов).
//in_stock: Наличие товара на складе (булево значение).
//created_at: Дата и время создания записи.
//updated_at: Дата и время последнего обновления записи.
//amount: количество.