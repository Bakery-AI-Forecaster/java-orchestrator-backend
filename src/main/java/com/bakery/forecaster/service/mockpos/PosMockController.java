package com.bakery.forecaster.service.mockpos;

import io.swagger.v3.oas.annotations.Hidden;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;


@RestController
@RequestMapping("/api/mock/pos")
@RequiredArgsConstructor
@Hidden
public class PosMockController {

    private final PosStubService posStubService;

    // Пример вызова: http://localhost:8080/api/mock/pos/sales?date=2025-05-19
    @GetMapping("/sales")
    public List<PosSaleDto> getSales(
            @RequestParam("date") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date
    ) {
        return posStubService.generateSalesForDate(date);
    }
}