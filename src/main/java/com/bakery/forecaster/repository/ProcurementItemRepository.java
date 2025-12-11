package com.bakery.forecaster.repository;
import com.bakery.forecaster.model.ProcurementItem;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProcurementItemRepository extends JpaRepository<ProcurementItem, Long> {}