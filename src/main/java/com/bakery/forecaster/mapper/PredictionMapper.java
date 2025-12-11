package com.bakery.forecaster.mapper;

import com.bakery.forecaster.dto.DailyWeatherForecastDto;
import com.bakery.forecaster.dto.ml.MlPredictRequestItemDto;
import com.bakery.forecaster.model.Product;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

@Component
public class PredictionMapper {

    /**
     * Создает список DTO для запроса прогноза в ML-сервис.
     * @param products Список всех товаров из нашей БД.
     * @param weather Прогноз погоды на завтра.
     * @param forecastDate Дата, на которую делаем прогноз.
     * @return Готовый список DTO для отправки в MlServiceClient.
     */
    public List<MlPredictRequestItemDto> toPredictRequestDtoList(List<Product> products,
                                                                 DailyWeatherForecastDto weather,
                                                                 LocalDate forecastDate) {
        // TODO: В будущем можно добавить логику определения праздников и промо-акций
        final int isHoliday = 0;
        final int isPromo = 0;

        return products.stream()
                .map(product -> new MlPredictRequestItemDto(
                        forecastDate,
                        product.getSku(),
                        product.getPrice(),
                        isPromo,
                        weather.getAverageTemperature(),
                        weather.getPredominantWeather(),
                        isHoliday
                ))
                .toList();
    }
}