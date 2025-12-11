package com.bakery.forecaster.repository;
import com.bakery.forecaster.model.ForecastItem;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ForecastItemRepository extends JpaRepository<ForecastItem, Long> {}