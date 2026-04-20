package org.example.zestio.service;

import org.example.zestio.dto.HealthResponse;
import org.example.zestio.model.UserProfile;
import org.example.zestio.repository.UserProfileRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.Period;

import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.Period;

@Service
public class HealthService {

    private final UserProfileRepository profileRepo;

    public HealthService(UserProfileRepository profileRepo) {
        this.profileRepo = profileRepo;
    }

    public HealthResponse calculateFromUser(Long userId) {

        UserProfile profile = profileRepo.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("User profile not found"));

        int age = Period.between(profile.getDateOfBirth(), LocalDate.now()).getYears();

        double bmi = calculateBMI(profile.getWeight(), profile.getHeight());
        double bmr = calculateBMR(profile.getWeight(), profile.getHeight(), age, profile.getGender());
        double tdee = calculateTDEE(bmr, profile.getActivityLevel());

        return new HealthResponse(
                round(bmi),
                round(bmr),
                round(tdee),
                getBMICategory(bmi)
        );
    }

    // ===== giữ nguyên các hàm cũ =====

    private double calculateBMI(double weight, double height) {
        double h = height / 100;
        return weight / (h * h);
    }

    private double calculateBMR(double weight, double height, int age, String gender) {
        if (gender.equalsIgnoreCase("male")) {
            return 10 * weight + 6.25 * height - 5 * age + 5;
        } else {
            return 10 * weight + 6.25 * height - 5 * age - 161;
        }
    }

    private double calculateTDEE(double bmr, String activityLevel) {
        double factor;

        switch (activityLevel.toLowerCase()) {
            case "light": factor = 1.375; break;
            case "moderate": factor = 1.55; break;
            case "active": factor = 1.725; break;
            case "very_active": factor = 1.9; break;
            default: factor = 1.2;
        }

        return bmr * factor;
    }

    private String getBMICategory(double bmi) {
        if (bmi < 18.5) return "Underweight";
        else if (bmi < 25) return "Normal";
        else if (bmi < 30) return "Overweight";
        else return "Obese";
    }

    private double round(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
    public UserProfile updateNutritionGoals(Long userId, UserProfile inputData) {
        // 1. Tìm profile cũ, nếu KHÔNG CÓ thì tạo object mới (Không dùng orElseThrow nữa)
        UserProfile profile = profileRepo.findByUserId(userId)
                .orElse(new UserProfile());

        // 2. Cập nhật thông tin từ khảo sát (inputData) vào profile
        profile.setUser(inputData.getUser());
        profile.setFullName(inputData.getFullName());
        profile.setGender(inputData.getGender());
        profile.setDateOfBirth(inputData.getDateOfBirth());
        profile.setHeight(inputData.getHeight());
        profile.setWeight(inputData.getWeight());
        profile.setGoal(inputData.getGoal());
        profile.setActivityLevel(inputData.getActivityLevel());

        // Kiểm tra an toàn: Nếu chưa có ngày sinh hoặc chỉ số thì lưu tạm rồi thoát để tránh lỗi tính toán
        if (profile.getDateOfBirth() == null || profile.getWeight() == null || profile.getHeight() == null) {
            return profileRepo.save(profile);
        }

        // 3. Dùng chính các hàm bạn đã viết để tính toán
        int age = java.time.Period.between(profile.getDateOfBirth(), java.time.LocalDate.now()).getYears();
        double bmr = calculateBMR(profile.getWeight(), profile.getHeight(), age, profile.getGender());
        double tdee = calculateTDEE(bmr, profile.getActivityLevel());

        // 4. Tính toán mục tiêu Calo dựa trên Goal
        double targetCalories = tdee;
        if ("lose_weight".equalsIgnoreCase(profile.getGoal())) {
            targetCalories = tdee - 500;
        } else if ("gain_weight".equalsIgnoreCase(profile.getGoal())) {
            targetCalories = tdee + 500;
        }

        // 5. Lưu kết quả tính toán vào Profile
        profile.setTargetCalories(round(targetCalories));
        profile.setTargetProtein(round((targetCalories * 0.3) / 4)); // 30% Đạm
        profile.setTargetCarbs(round((targetCalories * 0.5) / 4));   // 50% Đường bột
        profile.setTargetFat(round((targetCalories * 0.2) / 9));     // 20% Chất béo

        return profileRepo.save(profile);
    }
}