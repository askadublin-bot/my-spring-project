package com.example.CosmetikShop.controllers;



import com.example.CosmetikShop.models.Product;
import com.example.CosmetikShop.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.print.attribute.standard.Destination;
import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.*;
import java.util.*;

import org.springframework.web.multipart.MultipartFile;
import java.nio.file.Files;
import java.nio.file.Path;

@Controller
public class CorrectController {

    @Autowired
    private ProductRepository productRepository;

    // Этот метод отвечает за отображение всех товаров без фильтрации
    @GetMapping("/correct/correct")
    public String correct(Model model) {
        List<Product> products = (List<Product>) productRepository.findAll();
        System.out.println("Retrieved goods count: " + products.size());
        model.addAttribute("products", products);
        return "correct/correct"; // путь к  к шаблону templates/correct/correct.html
    }
    // Этот метод отвечает за отображение товаров с фильтрами
    @GetMapping("/correct/correct/filter")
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
        List<Product> products = productRepository.findWithFilters(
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
        return "correct/correct";
    }

    @GetMapping("/correct/new")
    public String showAddProductForm(Model model) {
        model.addAttribute("product", new Product());
        return "correct/new";
    }
    @PostMapping("/correct/save")
    public String saveProduct(@RequestParam String name,
                              @RequestParam String description,
                              @RequestParam BigDecimal price,
                              @RequestParam("imageUrl") MultipartFile imageFile,
                              //   @RequestParam String imageUrl,
                              @RequestParam Product.Category category,
                              @RequestParam String brand,
                              @RequestParam String volume,
                              @RequestParam Integer inStock,
                              @RequestParam Integer amount,
                              Model model) throws IOException  {
        if (imageFile.isEmpty()) {
            return "redirect:/correct/correct?error=file";
        }

        if (imageFile.getSize() > 2 * 1024 * 1024) {
            return "redirect:/correct/correct?error=size";
        }
        String uploadDir = "uploads/img/";
        // Расширение
        String extension = imageFile.getOriginalFilename()
                .substring(imageFile.getOriginalFilename().lastIndexOf("."));
        // Генерация короткого уникального имени
        int shortCode = (int)(Math.random() * 100000);
        String fileName = "img_" + shortCode + extension;
        // Сохраняем файл
        Path filePath = Paths.get(uploadDir, fileName);
        Files.createDirectories(filePath.getParent());
        Files.write(filePath, imageFile.getBytes());
        // Сохраняем товар
        Product product = new Product();
        product.setName(name);
        product.setDescription(description);
        product.setPrice(price);
        product.setImageUrl(fileName);
        product.setCategory(category);
        product.setBrand(brand);
        product.setVolume(volume);
        product.setInStock(inStock);
        product.setAmount(amount);
        product.setCreatedAt(new Date());  // устанавливаем дату сейчас
        product.setUpdatedAt(new Date());
        productRepository.save(product);
        return "redirect:/correct/correct";
    }





    @GetMapping("/correct/edit/{id}")
    public String edit(@PathVariable(value="id") Long id , Model model) {
        if(!productRepository.existsById(id)){
            return "redirect:/correct";
        }
        Optional<Product> product =productRepository.findById(id);
        ArrayList<Product> res = new ArrayList<>();
        product.ifPresent(res::add);
        model.addAttribute("product", res);
        return "correct/edit"; // путь к templates/correct/correct.html
    }

    @PostMapping("/correct/edit/{id}")
    public String editProduct(@PathVariable(value="id") Long id ,
                              @RequestParam String name,
                              @RequestParam String description,
                              @RequestParam BigDecimal price,
                              @RequestParam(required = false) MultipartFile imageFile, //если пользователь не загрузил файл может быть false чтоб не было ошибки
                              //  @RequestParam String imageUrl,
                              @RequestParam Product.Category category,
                              @RequestParam String brand,
                              @RequestParam String volume,
                              @RequestParam Integer inStock,
                              @RequestParam Integer amount,
                              //     @RequestParam Date createdAt,
                              //    @RequestParam Date updatedAt,
                              Model model) throws IOException {
        // Обновляем основные поля
        Product product = productRepository.findById(id).orElseThrow();
        product.setName(name);
        product.setDescription(description);
        product.setPrice(price);
        //   product.setImageUrl(imageUrl);
        product.setCategory(category);
        product.setBrand(brand);
        product.setVolume(volume);
        product.setInStock(inStock);
        product.setAmount(amount);
        //     product.setCreatedAt(createdAt);  // устанавливаем дату сейчас
        //    product.setUpdatedAt(updatedAt);

        // Обработка нового файла
        if (imageFile != null && !imageFile.isEmpty()) {
            String uploadDir = "uploads/img/";

            // Удаляем старый файл
            String oldFile = product.getImageUrl();
            if (oldFile != null && !oldFile.isEmpty()) {
                Path oldPath = Paths.get(uploadDir, oldFile);
                Files.deleteIfExists(oldPath);
            }
            // Создаём новое имя
            String extension = imageFile.getOriginalFilename()
                    .substring(imageFile.getOriginalFilename().lastIndexOf("."));
            int shortCode = (int)(Math.random() * 100000);
            String fileName = "img_" + shortCode + extension;

            // Сохраняем новый файл
            Path newPath = Paths.get(uploadDir, fileName);
            Files.createDirectories(newPath.getParent());
            Files.write(newPath, imageFile.getBytes());

            // Обновляем ссылку на файл
            product.setImageUrl(fileName);
        }

        productRepository.save(product);
        return "redirect:/correct/correct";
    }

    @PostMapping("/correct/delete/{id}")
    public   String delete(@PathVariable(value="id") Long id , Model model){
        Product product = productRepository.findById(id).orElseThrow();
        productRepository.delete(product);
        return "redirect:/correct/correct";
    }
}






