package org.example.zestio.controller;

import org.example.zestio.dto.DailySummaryResponse;
import org.example.zestio.model.DailyLog;
import org.example.zestio.model.MealLog;
import org.example.zestio.model.UserProfile;
import org.example.zestio.repository.DailyLogRepository;
import org.example.zestio.repository.MealLogRepository;
import org.example.zestio.repository.UserProfileRepository;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/logs")
@CrossOrigin("*")
public class DailySummaryController {

    private final DailyLogRepository dailyLogRepo;
    private final UserProfileRepository profileRepo;

    public DailySummaryController(DailyLogRepository dailyLogRepo, UserProfileRepository profileRepo) {
        this.dailyLogRepo = dailyLogRepo;
        this.profileRepo = profileRepo;
    }

    @GetMapping("/summary/{userId}")
    public DailySummaryResponse getSummary(@PathVariable Long userId) {
        LocalDate today = LocalDate.now();

        // 1. Lấy Target từ Profile
        UserProfile profile = profileRepo.findByUserId(userId).orElse(null);
        double target = (profile != null) ? profile.getTargetCalories() : 2000.0;

        // 2. QUAN TRỌNG: Gọi DailyLogRepository thay vì MealLogRepository
        // Bạn cần tạo hàm: findByUserIdAndLogDate(userId, today) trong DailyLogRepository
        List<DailyLog> logs = dailyLogRepo.findByUserIdAndLogDate(userId, today);

        System.out.println("Số lượng món ăn tìm thấy trong daily_logs: " + logs.size());

        // 3. Cộng dồn số liệu từ bảng daily_logs
        double consumed = logs.stream()
                .mapToDouble(log -> log.getTotalCalories() != null ? log.getTotalCalories() : 0)
                .sum();

        // Vì DailyLog hiện tại của Chanh chưa có trường Protein, Carbs, Fat
        // nên mình tạm thời lấy từ bảng FoodLibrary liên kết sang
        double protein = logs.stream()
                .filter(log -> log.getFood() != null)
                .mapToDouble(log -> log.getFood().getProtein() * log.getQuantity())
                .sum();

        double carbs = logs.stream()
                .filter(log -> log.getFood() != null)
                .mapToDouble(log -> log.getFood().getCarbs() * log.getQuantity())
                .sum();

        double fat = logs.stream()
                .filter(log -> log.getFood() != null)
                .mapToDouble(log -> log.getFood().getFat() * log.getQuantity())
                .sum();

        return new DailySummaryResponse(
                target,
                consumed,
                Math.max(0, target - consumed),
                protein,
                carbs,
                fat
        );
    }
}