package com.bakery.forecaster.repository;

import com.bakery.forecaster.model.ForecastPlan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.Optional;

public interface ForecastPlanRepository extends JpaRepository<ForecastPlan, Long> {

    /**
     * Находит план по дате и СРАЗУ ЖЕ загружает связанные коллекции.
     * Это решает проблему LazyInitializationException.
     *
     * @param date Целевая дата.
     * @return Optional с планом или пустой.
     */
    @Query("SELECT fp FROM ForecastPlan fp " +
            "LEFT JOIN FETCH fp.forecastItems fi " +
            "LEFT JOIN FETCH fp.procurementItems pi " +
            "LEFT JOIN FETCH fi.product " +        // Также подтягиваем Продукты
            "LEFT JOIN FETCH pi.ingredient " +   // и Ингредиенты, чтобы избежать N+1 запросов
            "WHERE fp.date = :date")
    Optional<ForecastPlan> findByDateWithDetails(@Param("date") LocalDate date);

    Optional<ForecastPlan> findByDate(LocalDate date);
}