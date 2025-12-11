package com.bakery.forecaster;

import com.bakery.forecaster.repository.ProductRepository;
import com.bakery.forecaster.repository.RecipeRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableAsync
@EnableScheduling
public class ForecasterApplication {

	public static void main(String[] args) {
		SpringApplication.run(ForecasterApplication.class, args);
	}

	// Этот метод выполнится сразу после успешного старта приложения
//	@Bean
//	public CommandLineRunner demo(ProductRepository productRepo, RecipeRepository recipeRepo) {
//		return (args) -> {
//			System.out.println("------------------------------------------------");
//			System.out.println("SMOKE TEST: Проверка подключения к БД и справочников");
//
//			long productCount = productRepo.count();
//			System.out.println("Всего товаров в БД: " + productCount);
//
//			if (productCount > 0) {
//				System.out.println("Пример товаров:");
//				productRepo.findAll().stream()
//						.limit(3)
//						.forEach(p -> System.out.println(" - " + p.getName() + " (" + p.getSku() + ")"));
//			}
//
//			long recipeRows = recipeRepo.count();
//			System.out.println("Всего записей в рецептах: " + recipeRows);
//			System.out.println("------------------------------------------------");
//		};
//	}

}
