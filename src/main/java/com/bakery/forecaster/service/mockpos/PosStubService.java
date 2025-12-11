package com.bakery.forecaster.service.mockpos;

import com.bakery.forecaster.model.Product;
import com.bakery.forecaster.repository.ProductRepository;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

@Service
@RequiredArgsConstructor
@Slf4j
public class PosStubService {

    private final ProductRepository productRepository;
    private final WeatherGenerator weatherGenerator;
    private final CalendarGenerator calendarGenerator;

    private final Map<String, SimulationProfile> profiles = new HashMap<>();

    @PostConstruct
    public void init() {
        // Данные из JSON (коэффициенты поведения)
        profiles.put("BR-001", new SimulationProfile(400, 0.01, 0.8, 1.1));
        profiles.put("BR-002", new SimulationProfile(250, 0.01, 0.9, 1.1));
        profiles.put("BG-001", new SimulationProfile(300, 0.05, 1.5, 1.2));
        profiles.put("CR-001", new SimulationProfile(150, 0.20, 1.3, 1.5));
        profiles.put("CR-002", new SimulationProfile(130, 0.20, 1.4, 1.5));
        profiles.put("DN-001", new SimulationProfile(100, 0.30, 1.2, 1.8));
        profiles.put("DN-002", new SimulationProfile(110, 0.30, 1.2, 1.8));
        profiles.put("PT-001", new SimulationProfile(200, 0.10, 1.0, 1.3));
        profiles.put("PT-002", new SimulationProfile(180, 0.15, 1.1, 1.3));
        profiles.put("CK-001", new SimulationProfile(40, 0.10, 2.5, 1.6));
        profiles.put("CK-002", new SimulationProfile(45, 0.10, 2.5, 1.6));
        profiles.put("CK-FULL", new SimulationProfile(5, 0.00, 5.0, 1.2));
        profiles.put("EC-001", new SimulationProfile(80, 0.20, 1.8, 1.4));
        profiles.put("CF-001", new SimulationProfile(350, 0.40, 1.5, 1.2));
        profiles.put("CF-002", new SimulationProfile(300, 0.40, 1.5, 1.2));
    }

    public List<PosSaleDto> generateSalesForDate(LocalDate date) {
        log.info("Generating Mock POS data for {}", date);

        var weather = weatherGenerator.generate(date);
        boolean isWeekend = calendarGenerator.isWeekend(date);
        boolean isHoliday = calendarGenerator.isHoliday(date);

        List<Product> products = productRepository.findAll();
        List<PosSaleDto> result = new ArrayList<>();

        for (Product product : products) {
            var profile = profiles.getOrDefault(product.getSku(), new SimulationProfile(100, 0.1, 1.0, 1.0));

            // 1. Промо?
            boolean isPromo = !product.getName().contains("Хлеб") && ThreadLocalRandom.current().nextDouble() < 0.1;

            // 2. Цена
            double priceMult = isPromo ? 0.8 : ThreadLocalRandom.current().nextDouble(0.98, 1.02);
            BigDecimal currentPrice = product.getPrice()
                    .multiply(BigDecimal.valueOf(priceMult))
                    .setScale(2, java.math.RoundingMode.HALF_UP);

            // 3. Расчет количества (Demand Logic)
            double demand = profile.getBaseDemand();
            if (isWeekend) demand *= 1.2;
            if (isHoliday) demand *= profile.getHolidayBoost();

            // Погода влияет только если плохая
            if (weather.type() == WeatherType.Rainy ||
                    weather.type() == WeatherType.Snowy) {
                demand *= (1.0 - profile.getWeatherSensitivity());
            }

            if (isPromo) demand *= profile.getPromoLift();

            // Шум
            double noise = ThreadLocalRandom.current().nextDouble(0.85, 1.15);
            int qty = (int) (demand * noise);
            if (qty < 0) qty = 0;

            result.add(new PosSaleDto(
                    date,
                    product.getSku(),
                    currentPrice,
                    isPromo ? 1 : 0,
                    weather.temperature(),
                    weather.type(),
                    isHoliday ? 1 : 0,
                    qty
            ));
        }
        return result;
    }
}