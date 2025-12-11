package com.bakery.forecaster.mapper;

import com.bakery.forecaster.dto.ml.MlSaleDataDto;
import com.bakery.forecaster.service.mockpos.PosSaleDto;
import com.bakery.forecaster.model.FactSale;
import com.bakery.forecaster.model.Product;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Objects;

@Component
@Slf4j
public class SaleMapper {

    /**
     * Преобразует список DTO продаж в список DTO
     * для отправки на обучение ML модели
     * @param posSales
     * @return Список MlSaleDataDto
     */
    public List<MlSaleDataDto> toMlSaleDataDtoList(List<PosSaleDto> posSales) {
        return posSales.stream()
                .map(this::toMlSaleDataDto)
                .toList();
    }

    /**
     * Преобразует список DTO продаж в список сущностей FactSale.
     * @param dtoList Список DTO, полученный от POS-системы.
     * @param productsMap Карта для быстрого поиска товаров по SKU (ключ - SKU, значение - Product).
     * @return Список сущностей FactSale, готовых к сохранению.
     */
    public List<FactSale> toEntityList(List<PosSaleDto> dtoList, Map<String, Product> productsMap) {
        return dtoList.stream()
                .map(dto -> {
                    Product product = productsMap.get(dto.getSku());
                    if (product == null) {
                        log.warn("Не найден товар с SKU: {}. Продажа пропущена.", dto.getSku());
                        return null; // Пропускаем, если товар не был найден в нашей БД
                    }
                    return toEntity(dto, product);
                })
                .filter(Objects::nonNull) // Убираем пропущенные (null) записи
                .toList();
    }

    private FactSale toEntity(PosSaleDto dto, Product product) {
        FactSale factSale = new FactSale();
        factSale.setDate(dto.getDate());
        factSale.setProduct(product);
        factSale.setQuantity(dto.getQuantitySold());
        return factSale;
    }

    private MlSaleDataDto toMlSaleDataDto(PosSaleDto posDto) {
        return new MlSaleDataDto(
                posDto.getDate(),
                posDto.getSku(),
                posDto.getPrice(),
                posDto.getIsPromo(),
                posDto.getTemperature(),
                posDto.getWeatherType(),
                posDto.getIsHoliday(),
                posDto.getQuantitySold()
        );
    }
}