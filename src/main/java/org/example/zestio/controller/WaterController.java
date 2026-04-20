package org.example.zestio.controller;

import org.example.zestio.model.User;
import org.example.zestio.model.WaterLog;
import org.example.zestio.repository.UserRepository;
import org.example.zestio.repository.WaterLogRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.Map;

@RestController
@RequestMapping("/api/water")
public class WaterController {
    @Autowired
    private WaterLogRepository waterRepo;
    @Autowired
    private UserRepository userRepo;

    @PostMapping("/{userId}/add")
    public ResponseEntity<?> addWater(@PathVariable Long userId, @RequestBody Map<String, Integer> payload) {
        // 1. Tìm User từ DB (Giả sử Chanh đã có UserRepository)
        User user = userRepo.findById(userId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy User!"));

        // 2. Lấy amount từ payload
        Integer amount = payload.get("amount");

        // 3. Tạo log và gán ĐẦY ĐỦ thông tin
        WaterLog log = new WaterLog();
        log.setAmount(amount);
        log.setUser(user); // QUAN TRỌNG: Phải gán User vào đây thì DB mới nhận
        log.setLogDate(LocalDate.now());

        waterRepo.save(log);

        return ResponseEntity.ok().build();
    }

    // 2. Lấy tổng lượng nước hôm nay
    @GetMapping("/{userId}/today")
    public Integer getTodayWater(@PathVariable Long userId) {
        return waterRepo.findByUserIdAndLogDate(userId, LocalDate.now())
                .stream()
                .mapToInt(WaterLog::getAmount)
                .sum();
    }
}
