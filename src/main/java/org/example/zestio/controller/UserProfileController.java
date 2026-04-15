package org.example.zestio.controller;

import org.example.zestio.model.UserProfile;
import org.example.zestio.repository.UserProfileRepository;
import org.example.zestio.service.HealthService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/profiles")
@CrossOrigin("*") // Để React gọi được API
public class UserProfileController {

    private final HealthService healthService;
    private final UserProfileRepository profileRepo;

    public UserProfileController(HealthService healthService, UserProfileRepository profileRepo) {
        this.healthService = healthService;
        this.profileRepo = profileRepo;
    }

    // API để cập nhật thông tin cá nhân và tính toán mục tiêu
    @PostMapping("/{userId}/update")
    public ResponseEntity<UserProfile> updateProfile(@PathVariable Long userId, @RequestBody UserProfile newProfile) {
        // 1. Tìm profile cũ hoặc tạo mới
        UserProfile profile = profileRepo.findByUserId(userId).orElse(new UserProfile());

        // 2. Cập nhật các thông tin cơ bản từ RequestBody
        profile.setUser(newProfile.getUser());
        profile.setFullName(newProfile.getFullName());
        profile.setGender(newProfile.getGender());
        profile.setDateOfBirth(newProfile.getDateOfBirth());
        profile.setHeight(newProfile.getHeight());
        profile.setWeight(newProfile.getWeight());
        profile.setGoal(newProfile.getGoal());
        profile.setActivityLevel(newProfile.getActivityLevel());

        // 3. Gọi hàm logic "thần thánh" trong HealthService để tính mục tiêu
        // (Nhớ thêm hàm updateNutritionGoals vào HealthService như mình gợi ý ở trên nhé)
        UserProfile updatedProfile = healthService.updateNutritionGoals(userId);

        return ResponseEntity.ok(updatedProfile);
    }

    // API để lấy thông tin profile hiện tại
    @GetMapping("/{userId}")
    public ResponseEntity<UserProfile> getProfile(@PathVariable Long userId) {
        return profileRepo.findByUserId(userId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}
