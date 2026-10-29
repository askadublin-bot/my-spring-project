package com.example.CosmetikShop.repository;




import com.example.CosmetikShop.models.Product;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;

import java.awt.print.Pageable;
import java.math.BigDecimal;
import java.util.List;


public interface ProductRepository extends CrudRepository<Product, Long> {

    @Query("SELECT p FROM Product p WHERE " +
            "(:keyword IS NULL OR " +
            "LOWER(p.name) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
            "LOWER(p.description) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
            "LOWER(p.brand) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
            "CAST(p.id AS string) LIKE CONCAT('%', :keyword, '%') OR " +
            "CAST(p.price AS string) LIKE CONCAT('%', :keyword, '%') OR " +
            "CAST(p.amount AS string) LIKE CONCAT('%', :keyword, '%') OR " +
            "CAST(p.inStock AS string) LIKE CONCAT('%', :keyword, '%')) " +
            "AND (:minPrice IS NULL OR p.price >= :minPrice) " +
            "AND (:maxPrice IS NULL OR p.price <= :maxPrice) " +
            "AND (:category IS NULL OR p.category = :category) " +
            "AND (" +
            "     :inStockOnly IS NULL OR " +
            "     (:inStockOnly = TRUE AND p.inStock > 0) OR " +
            "     (:inStockOnly = FALSE AND p.inStock = 0))")
    List<Product> findWithFilters(
            @Param("keyword") String keyword,
            @Param("minPrice") BigDecimal minPrice,
            @Param("maxPrice") BigDecimal maxPrice,
            @Param("category") Product.Category category,
            @Param("inStockOnly") Boolean inStockOnly
    );

    List<Product> findByCategory(Product.Category category);//  для контролера сортировки

    List<Product> findByCategoryOrderBySalesCountDesc(Product.Category category);

}


//% — это подстановочный символ, означающий "любое количество любых символов" (в том числе ноль символов).
// :keyword — поисковое слово, введённое пользователем,
//
//LOWER(...) — приводит всё к нижнему регистру, чтобы поиск был без учёта регистра,
//CONCAT('%', :keyword, '%') — добавляет % до и после слова — поиск по подстроке,
//LOWER() — регистронезависимый поиск,
//CAST(... AS string) — преобразуем числа в строки (для сравнения с текстовым keyword).
//LIKE	Поиск по шаблону (используется в WHERE)