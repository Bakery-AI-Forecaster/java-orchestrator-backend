package com.bakery.forecaster.job;

import com.bakery.forecaster.service.OrchestratorService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
@RequiredArgsConstructor
@Slf4j
public class NightlyJob {

    private final OrchestratorService orchestratorService;

    /**
     * Запускает ночной процесс генерации плана каждый день в 01:00 ночи.
     * CRON: [секунда] [минута] [час] [день месяца] [месяц] [день недели]
     * "0 0 1 * * ?" -> "в 0 секунд, 0 минут, в 1 час, каждый день, каждый месяц, в любой день недели"
     * "0 * * * * ?" -> запускать каждую минуту
     */
    @Scheduled(cron = "${jobs.nightly-process.cron}")
    public void runNightlyProcess() {
        log.info("--- [ШЕДУЛЕР] Запуск автоматического ночного процесса ---");
        // Запускаем процесс для СЕГОДНЯШНЕЙ даты
        orchestratorService.startNightlyProcess(LocalDate.now());
    }
}