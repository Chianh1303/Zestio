package org.example.zestio.controller;

import org.example.zestio.model.User;
import org.example.zestio.model.UserProfile;
import org.example.zestio.repository.UserProfileRepository;
import org.example.zestio.repository.UserRepository;
import org.example.zestio.service.HealthService;
import org.example.zestio.service.UserProfileService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/profiles")
@CrossOrigin("*") // Để React gọi được API
public class UserProfileController {

    @Autowired
    private UserProfileService profileService;
    @Autowired
    private UserRepository userRepo;

    private final HealthService healthService;
    private final UserProfileRepository profileRepo;

    public UserProfileController(HealthService healthService, UserProfileRepository profileRepo) {
        this.healthService = healthService;
        this.profileRepo = profileRepo;
    }

    // API để cập nhật thông tin cá nhân và tính toán mục tiêu
    @PostMapping("/{userId}/update")
    public ResponseEntity<UserProfile> updateProfile(@PathVariable Long userId, @RequestBody UserProfile newProfile) {
        // Không cần gán tay từng dòng ở đây nữa
        // Chỉ cần gọi Service và truyền cả 'newProfile' vào là xong!
        UserProfile updatedProfile = healthService.updateNutritionGoals(userId, newProfile);

        return ResponseEntity.ok(updatedProfile);
    }

    // API để lấy thông tin profile hiện tại
    @GetMapping("/{userId}")
    public ResponseEntity<UserProfile> getProfile(@PathVariable Long userId) {
        return profileRepo.findByUserId(userId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/{userId}")
    public UserProfile saveProfile(@PathVariable Long userId, @RequestBody UserProfile profileData) {
        // Tìm profile cũ hoặc tạo mới (Giả sử bạn đã có logic lấy User từ DB)
        UserProfile profile = profileRepo.findByUserId(userId).orElse(new UserProfile());

        // Map dữ liệu từ RequestBody vào Entity của Chanh
        profile.setFullName(profileData.getFullName());
        profile.setGender(profileData.getGender());
        profile.setDateOfBirth(profileData.getDateOfBirth());
        profile.setHeight(profileData.getHeight());
        profile.setWeight(profileData.getWeight());
        profile.setGoal(profileData.getGoal());
        profile.setActivityLevel(profileData.getActivityLevel());
        User user = userRepo.findById(userId).orElseThrow();
         profile.setUser(user);

        // Thực hiện tính toán các chỉ số Target
        profileService.calculateAndSetTargets(profile);

        return profileRepo.save(profile);
    }
}
