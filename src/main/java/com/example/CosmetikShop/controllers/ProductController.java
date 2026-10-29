package com.example.CosmetikShop.controllers;
import com.example.CosmetikShop.models.Product;
import com.example.CosmetikShop.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;


@Controller

public class ProductController {

    @Autowired
    private ProductRepository productRepository;
    @GetMapping("/product1")
    public String productList(Model model) {
        List<Product> products = (List<Product>) productRepository.findAll();
        System.out.println("Retrieved goods count: " + products.size()); // Отладочный вывод в консоль
        model.addAttribute("products", products);
        return "productList";     }

    @GetMapping("sort/sort")
    public String filterByCategory(@RequestParam(required = false, defaultValue = "ALL") String category, Model model) {
        Iterable<Product> products;
        if (!category.equalsIgnoreCase("ALL")) {
            try {
                Product.Category categoryEnum = Product.Category.valueOf(category.toUpperCase());
                products = productRepository.findByCategory(categoryEnum);
            } catch (IllegalArgumentException e) {
                products = productRepository.findAll(); // если категория некорректная
            }
        } else {
            products = productRepository.findAll();
        }
        model.addAttribute("products", products);
        model.addAttribute("displayCategory", category); // отформатирован для читаемости
        return "sort/sort";
    }




    @GetMapping("/sort/sort/filter")
    public String showFilteredProducts(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(required = false) String category,
            @RequestParam(required = false, defaultValue = "0") Integer inStock,
            Model model
    ) {
        // Очистка строк
        if (category != null && category.trim().isEmpty()) category = null;
        //  Установка дефолтных значений для чисел и отметки о наличии товара
        if (minPrice == null) minPrice = BigDecimal.ZERO;
        if (maxPrice == null) maxPrice = new BigDecimal("1000000");


//  Преобразование категории
        Product.Category categoryEnum = null;
        if (category != null && !category.isBlank() && !category.equalsIgnoreCase("ALL")) {
            try {
                categoryEnum = Product.Category.valueOf(category.toUpperCase());
            } catch (IllegalArgumentException e) {
                // Некорректная категория — игнорируем
            }
        }

        // Определим, нужно ли фильтровать по наличию
        Boolean inStockOnly = null;
        if (inStock != null) {
            if (inStock == 1) {
                inStockOnly = true;  // только в наличии
            } else if (inStock == -1) {
                inStockOnly = false; // только отсутствующие
            }
        }

        //  Получаем товары
        List<Product> products = productRepository.findWithFilters(  // то же самое что и для correct filter используеться
                keyword != null ? keyword.toLowerCase() : null,
                minPrice,
                maxPrice,
                categoryEnum,
                inStockOnly
        );

        //  Модель
        model.addAttribute("products", products);
        model.addAttribute("param", Map.of(
                "keyword", keyword,
                "minPrice", minPrice,
                "maxPrice", maxPrice,
                "category", category,
                "inStock", inStock.toString()
        ));
        return "sort/sort";
    }
}
