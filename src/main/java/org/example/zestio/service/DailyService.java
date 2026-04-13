package org.example.zestio.service;


import org.example.zestio.model.DailyLog;
import org.example.zestio.model.FoodLibrary;
import org.example.zestio.model.User;
import org.example.zestio.repository.DailyLogRepository;
import org.example.zestio.repository.FoodLibraryRepository;
import org.example.zestio.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class DailyService {


        private final DailyLogRepository logRepository;
        private final FoodLibraryRepository foodRepository;
        private final UserRepository userRepository;
        private final HealthService healthService; // Thêm cái này để lấy TDEE

        public DailyService(DailyLogRepository logRepository,
                            FoodLibraryRepository foodRepository,
                            UserRepository userRepository,
                            HealthService healthService) {
            this.logRepository = logRepository;
            this.foodRepository = foodRepository;
            this.userRepository = userRepository;
            this.healthService = healthService;
        }

    // Lưu một bữa ăn mới
    public DailyLog saveLog(Long userId, Long foodId, Double quantity) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        FoodLibrary food = foodRepository.findById(foodId)
                .orElseThrow(() -> new RuntimeException("Food not found"));

        DailyLog log = new DailyLog();
        log.setUser(user);
        log.setFood(food);
        log.setQuantity(quantity);
        log.setLogDate(LocalDate.now());
        // totalCalories sẽ tự tính nhờ @PrePersist trong Entity

        return logRepository.save(log);
    }

    // Tính tổng calo đã nạp trong ngày hôm nay
    public Double getTotalCaloriesToday(Long userId) {
        List<DailyLog> logs = logRepository.findByUserIdAndLogDate(userId, LocalDate.now());
        return logs.stream()
                .mapToDouble(DailyLog::getTotalCalories)
                .sum();
    }
    public String getDailyStatus(Long userId) {
        // 1. Lấy TDEE từ HealthService mà bạn làm lúc chiều
        double tdee = healthService.calculateFromUser(userId).getTdee();

        // 2. Lấy tổng calo đã ăn hôm nay
        double consumed = getTotalCaloriesToday(userId);

        // 3. Tính toán còn lại
        double remaining = tdee - consumed;

        return String.format("Mục tiêu: %.1f kcal | Đã nạp: %.1f kcal | Còn lại: %.1f kcal",
                tdee, consumed, remaining);
    }
}
