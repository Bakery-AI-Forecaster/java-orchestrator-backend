package com.bakery.forecaster.controller.ui;

import com.bakery.forecaster.dto.view.PlanViewDto;
import com.bakery.forecaster.dto.view.UpdatePlanForm;
import com.bakery.forecaster.mapper.PlanMapper;
import com.bakery.forecaster.model.ForecastPlan;
import com.bakery.forecaster.repository.ForecastPlanRepository;
import com.bakery.forecaster.service.OrchestratorService;
import com.bakery.forecaster.service.PlanService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.Optional;

@Controller
@RequiredArgsConstructor
@Slf4j
public class PlanController {

    private final PlanService planService;
    private final PlanMapper planMapper;
    private final OrchestratorService orchestratorService;

    @GetMapping("/plan")
    public String showPlanPage(@RequestParam(name = "date", required = false)
                               @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
                               LocalDate date,
                               Model model) {

        // Если дата в URL не указана, используем сегодняшнюю
        LocalDate targetDate = (date == null) ? LocalDate.now() : date;
        model.addAttribute("currentDate", targetDate); // Передаем дату на страницу для календаря

        // ВЫЗЫВАЕМ НАШ НОВЫЙ СЕРВИСНЫЙ МЕТОД
        Optional<ForecastPlan> planOpt = planService.findPlanByDateWithDetails(targetDate);

        if (planOpt.isPresent()) {
            // Если план найден, маппим его и передаем
            PlanViewDto planView = planMapper.toPlanViewDto(planOpt.get());
            model.addAttribute("plan", planView);
            model.addAttribute("planFound", true);
        } else {
            // Если план не найден, просто передаем флаг
            model.addAttribute("planFound", false);
        }

        return "plan"; // Имя HTML-файла: /resources/templates/plan.html
    }

    /**
     * Обрабатывает сохранение изменений в плане.
     * @param planId ID плана, который редактируется.
     * @param form DTO с новыми значениями.
     * @return Редирект обратно на страницу плана.
     */
    @PostMapping("/plan/{planId}/update")
    public String updatePlan(@PathVariable Long planId, UpdatePlanForm form, RedirectAttributes redirectAttributes) {
        // Вызываем сервис для обновления
        planService.updateAndRecalculatePlan(planId, form.getQuantities());

        // ДОБАВЛЯЕМ FLASH-СООБЩЕНИЕ
        redirectAttributes.addFlashAttribute("successMessage", "План успешно обновлен!");

        LocalDate planDate = planService.findPlanByIdWithDetails(planId)
                .map(ForecastPlan::getDate)
                .orElse(LocalDate.now());

        return "redirect:/plan?date=" + planDate;
    }

    /**
     * Обрабатывает утверждение плана.
     */
    @PostMapping("/plan/{planId}/approve")
    public String approvePlan(@PathVariable Long planId, RedirectAttributes redirectAttributes) {
        // Получаем результат выполнения
        boolean isApproved = planService.approvePlan(planId);

        // В зависимости от результата, кладем РАЗНЫЕ сообщения
        if (isApproved) {
            redirectAttributes.addFlashAttribute("successMessage", "План успешно утвержден и отправлен в систему 1С-Бухгалтерия!");
        } else {
            redirectAttributes.addFlashAttribute("errorMessage", "Этот план уже был утвержден ранее и не может быть изменен.");
        }

        LocalDate planDate = planService.findPlanByIdWithDetails(planId)
                .map(ForecastPlan::getDate)
                .orElse(LocalDate.now());

        return "redirect:/plan?date=" + planDate;
    }

    @PostMapping("/plan/generate")
    public String generatePlanForDate(@RequestParam("date")
                                      @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
                                      LocalDate date,
                                      RedirectAttributes redirectAttributes) {

        log.info("Ручной запуск генерации плана на дату: {}", date);
        orchestratorService.startNightlyProcess(date);

        redirectAttributes.addFlashAttribute("successMessage",
                "Процесс генерации плана на " + date + " запущен в фоновом режиме. Результат появится через несколько секунд.");

        // Перенаправляем обратно на страницу с той же датой
        return "redirect:/plan?date=" + date;
    }
}