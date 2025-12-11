package com.bakery.forecaster.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        // Создаем бин для шифрования паролей. Мы использовали BCrypt в миграции V2.
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf
                        .ignoringRequestMatchers("/api/**")
                )
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/swagger-ui/**", "/swagger-ui.html", "/v3/api-docs/**").permitAll()
                        .requestMatchers("/api/**").permitAll()
                        // Разрешаем доступ к главной странице и статическим ресурсам для всех
                        .requestMatchers("/", "/css/**", "/js/**").permitAll()
                        // Все остальные запросы требуют аутентификации
                        .anyRequest().authenticated()
                )
                .formLogin(form -> form
                        // Указываем URL нашей кастомной страницы логина
                        .loginPage("/login")
                        // Разрешаем доступ к странице логина для всех
                        .permitAll()
                        // URL, на который редиректит после успешного логина
                        .defaultSuccessUrl("/plan", true)
                )
                .logout(logout -> logout
                        // URL для выхода из системы
                        .logoutUrl("/logout")
                        // URL, на который редиректит после выхода
                        .logoutSuccessUrl("/login?logout")
                        .permitAll()
                );

        return http.build();
    }
}