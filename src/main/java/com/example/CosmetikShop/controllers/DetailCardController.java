package com.example.CosmetikShop.controllers;
import ch.qos.logback.core.model.Model;
import com.example.CosmetikShop.models.Product;
import com.example.CosmetikShop.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;

import java.util.List;
import java.util.ArrayList;
import java.util.Optional;

@Controller

public class DetailCardController {
    @Autowired
    private ProductRepository productRepository;

    @GetMapping("/productDetails/productDetails/{id}")
    public String productDetails(@PathVariable(value="id") Long id ,
                                 @RequestHeader(value = "Referer", required = false) String referer,   // новоу возврат  к последней url
                                 org.springframework.ui.Model model) {

            if(!productRepository.existsById(id)){
                return "redirect:/";
            }
            Optional<Product> product =productRepository.findById(id);
            ArrayList<Product> res = new ArrayList<>();
            product.ifPresent(res::add);
            model.addAttribute("product", res);
        model.addAttribute("backUrl", referer != null ? referer : "/");                                  // НОВОЕ
            return "productDetails/productDetails"; // путь к templates /productDetails/productDetails.html
        }

    }

