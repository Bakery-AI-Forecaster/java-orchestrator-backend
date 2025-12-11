package com.bakery.forecaster.service;

import com.bakery.forecaster.service.mockpos.PosSaleDto;
import com.bakery.forecaster.mapper.SaleMapper;
import com.bakery.forecaster.model.FactSale;
import com.bakery.forecaster.model.Product;
import com.bakery.forecaster.repository.FactSaleRepository;
import com.bakery.forecaster.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class SalesHistoryService {

    private final WebClient webClient;
    private final FactSaleRepository factSaleRepository;
    private final ProductRepository productRepository;
    private final SaleMapper saleMapper; // <-- ДОБАВИЛИ МАППЕР

    @Transactional
    public List<PosSaleDto> fetchAndSaveSales(LocalDate date) {
        log.info("Запрашиваем данные о продажах за {} из POS-системы...", date);

        List<PosSaleDto> salesFromPos = webClient.get()
                .uri("http://localhost:8080/api/mock/pos/sales?date={date}", date)
                .retrieve()
                .bodyToFlux(PosSaleDto.class)
                .collectList()
                .block();

        if (salesFromPos == null || salesFromPos.isEmpty()) {
            log.warn("Из POS-системы не поступило данных о продажах за {}", date);
            return List.of();
        }

        log.info("Получено {} записей о продажах. Начинаем сохранение...", salesFromPos.size());

        Map<String, Product> productsMap = productRepository.findAll().stream()
                .collect(Collectors.toMap(Product::getSku, product -> product));

        List<FactSale> salesToSave = saleMapper.toEntityList(salesFromPos, productsMap);

        factSaleRepository.saveAll(salesToSave);
        log.info("Успешно сохранено {} записей о продажах в БД.", salesToSave.size());

        return salesFromPos;
    }
}