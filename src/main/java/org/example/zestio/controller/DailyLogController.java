package org.example.zestio.controller;


import org.example.zestio.dto.DailySummaryDTO;
import org.example.zestio.model.DailyLog;
import org.example.zestio.service.DailyService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/logs")
public class DailyLogController {

    private final DailyService dailyService;

    public DailyLogController(DailyService dailyService) {
        this.dailyService = dailyService;
    }

    // API để lưu món ăn: /api/logs/add?userId=1&foodId=2&quantity=1.5
    @PostMapping("/add")
    public DailyLog addLog(@RequestParam Long userId,
                           @RequestParam Long foodId,
                           @RequestParam Double quantity) {
        return dailyService.saveLog(userId, foodId, quantity);
    }

    // API xem tổng calo đã ăn hôm nay: /api/logs/today/1
    @GetMapping("/today/{userId}")
    public Double getTodayCalories(@PathVariable Long userId) {
        return dailyService.getTotalCaloriesToday(userId);
    }
    @GetMapping("/summary/{userId}")
    public DailySummaryDTO getSummary(@PathVariable Long userId) {
        return dailyService.getDailySummary(userId);
    }
}
