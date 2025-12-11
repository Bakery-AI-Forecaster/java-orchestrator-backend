package com.bakery.forecaster.repository;

import com.bakery.forecaster.model.Recipe;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface RecipeRepository extends JpaRepository<Recipe, Long> {

    List<Recipe> findByProductId(Long productId);

    // Оптимизация: Получить рецепты сразу для списка товаров одним SQL-запросом
    // JOIN FETCH нужен, чтобы сразу подтянуть данные об Ингредиентах и избежать N+1 проблемы
    @Query("SELECT r FROM Recipe r JOIN FETCH r.ingredient WHERE r.product.id IN :productIds")
    List<Recipe> findAllByProductIds(@Param("productIds") List<Long> productIds);
}