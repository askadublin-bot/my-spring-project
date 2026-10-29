package com.example.CosmetikShop.controllers;


import com.example.CosmetikShop.models.Product;
import com.example.CosmetikShop.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import java.util.List;

@Controller
public class MainController {

    @Autowired
    private ProductRepository productRepository;


    @GetMapping("/")
    public String home(Model model) {
   /*      model.addAttribute("title", "Главная страница");
        return "home";
    }
  */

        //   model.addAttribute("popularProducts", new String[]{"Крем для лица", "Тушь для ресниц", "Шампунь для волос"});

        // данные для баннера и категорий
        model.addAttribute("bannerMessage", "Скидки до 50% на все товары!");
        model.addAttribute("categories", new String[]{"Крема для лица", "Косметика для макияжа", "Уход за волосами", "Парфюмерия"});

        // В блок популярные товары выводим по 2 самых продаваемых товара используем функцию getTopProductsByCategory
        model.addAttribute("skincareProducts", getTopProductsByCategory(Product.Category.SKINCARE));
        model.addAttribute("makeupProducts", getTopProductsByCategory(Product.Category.MAKEUP));
        model.addAttribute("haircareProducts", getTopProductsByCategory(Product.Category.HAIRCARE));
        model.addAttribute("perfumeProducts", getTopProductsByCategory(Product.Category.PERFUME));
        return "home"; // Имя шаблона, который мы создаём
    }

    private List<Product> getTopProductsByCategory(Product.Category category) {
        List<Product> allProducts = productRepository.findByCategoryOrderBySalesCountDesc(category);
        if (allProducts.size() > 2) {
            return allProducts.subList(0, 2); // берем только 2 товара
        } else {
            return allProducts; // если меньше 2 товаров, отдаем сколько есть
        }
    }

    @GetMapping("/aboutUs")
    public String about(Model model) {
        model.addAttribute("title", "About Us");
        return "aboutUs";
    }


}
