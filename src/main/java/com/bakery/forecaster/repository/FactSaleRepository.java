package com.bakery.forecaster.repository;

import com.bakery.forecaster.model.FactSale;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.List;

public interface FactSaleRepository extends JpaRepository<FactSale, Long> {

    List<FactSale> findByDateBetween(LocalDate startDate, LocalDate endDate);
}