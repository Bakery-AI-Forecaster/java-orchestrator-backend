package com.bakery.forecaster.client;

import com.bakery.forecaster.service.mockweather.dto.OpenWeatherResponseDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

@Component
@RequiredArgsConstructor
public class WeatherClient {
    private final WebClient webClient;

    public OpenWeatherResponseDto fetchWeatherForecast() {
        // ПОКА СМОТРИМ НА НАШ MOCK
        String url = "http://localhost:8080/api/mock/weather/forecast";

        // КОГДА БУДЕТ ГОТОВО, ЗАМЕНИМ НА ЭТО:
        // String apiKey = "ВАШ_КЛЮЧ";
        // String url = "https://api.openweathermap.org/data/2.5/forecast?lat=55.75&lon=37.61&appid=" + apiKey + "&units=metric";

        return webClient.get()
                .uri(url)
                .retrieve()
                .bodyToMono(OpenWeatherResponseDto.class)
                .block();
    }
}