package org.example.zestio.service;


import org.example.zestio.dto.DailySummaryDTO;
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
    public DailySummaryDTO getDailySummary(Long userId) {
        // 1. Lấy mục tiêu TDEE
        double tdee = healthService.calculateFromUser(userId).getTdee();

        // 2. Lấy tất cả log ăn uống hôm nay
        List<DailyLog> logs = logRepository.findByUserIdAndLogDate(userId, LocalDate.now());

        // 3. Tính toán tổng các chỉ số
        double consumedCal = 0;
        double p = 0;
        double c = 0;
        double f = 0;

        for (DailyLog log : logs) {
            double q = log.getQuantity(); // Giả sử quantity là hệ số nhân (ví dụ: 2 đơn vị)
            consumedCal += log.getTotalCalories();

            // Lấy thông tin dinh dưỡng gốc từ thư viện food
            p += log.getFood().getProtein() * q;
            c += log.getFood().getCarbs() * q;
            f += log.getFood().getFat() * q;
        }

        return new DailySummaryDTO(tdee, consumedCal, tdee - consumedCal, p, c, f);
    }
    public DailyLog updateLog(Long logId, Double newQuantity) {
        DailyLog log = logRepository.findById(logId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy nhật ký này"));

        log.setQuantity(newQuantity);
        // Tính toán lại tổng calo dựa trên món ăn cũ nhưng số lượng mới
        log.setTotalCalories(log.getFood().getCalories() * newQuantity);

        return logRepository.save(log);
    }

    // 2. Xóa một log
    public void deleteLog(Long logId) {
        if (!logRepository.existsById(logId)) {
            throw new RuntimeException("Không tìm thấy nhật ký để xóa");
        }
        logRepository.deleteById(logId);
    }
    public List<DailyLog> getLogsByDate(Long userId, LocalDate date) {
        return logRepository.findByUserIdAndLogDate(userId, date);
    }
}
