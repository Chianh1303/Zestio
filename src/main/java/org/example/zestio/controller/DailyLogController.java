package org.example.zestio.controller;


import org.example.zestio.dto.DailySummaryDTO;
import org.example.zestio.model.DailyLog;
import org.example.zestio.service.DailyService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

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

    // Cập nhật số lượng: /api/logs/update/5?quantity=2.0
    @PutMapping("/update/{logId}")
    public DailyLog update(@PathVariable Long logId, @RequestParam Double quantity) {
        return dailyService.updateLog(logId, quantity);
    }

    @DeleteMapping("/delete/{logId}")
    public ResponseEntity<?> delete(@PathVariable Long logId) {
        dailyService.deleteLog(logId);
        return ResponseEntity.ok().build(); // Trả về mã 200 OK không kèm body
    }
    @GetMapping("/list/{userId}")
    public List<DailyLog> getLogList(@PathVariable Long userId,
                                     @RequestParam(required = false) String date) {
        LocalDate logDate = (date != null) ? LocalDate.parse(date) : LocalDate.now();
        return dailyService.getLogsByDate(userId, logDate);
    }
}
