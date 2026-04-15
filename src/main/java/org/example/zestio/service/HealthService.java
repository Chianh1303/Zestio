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
    public UserProfile updateNutritionGoals(Long userId) {
        // 1. Lấy profile ra
        UserProfile profile = profileRepo.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Profile not found"));

        // 2. Dùng chính các hàm bạn đã viết để tính toán
        int age = Period.between(profile.getDateOfBirth(), LocalDate.now()).getYears();
        double bmr = calculateBMR(profile.getWeight(), profile.getHeight(), age, profile.getGender());
        double tdee = calculateTDEE(bmr, profile.getActivityLevel());

        // 3. Tính toán mục tiêu Calo dựa trên Goal (Giảm cân/Tăng cân)
        double targetCalories = tdee;
        if ("lose_weight".equalsIgnoreCase(profile.getGoal())) {
            targetCalories = tdee - 500; // Thâm hụt để giảm cân
        } else if ("gain_weight".equalsIgnoreCase(profile.getGoal())) {
            targetCalories = tdee + 500; // Thặng dư để tăng cân
        }

        // 4. Lưu kết quả vào Profile (Dùng lại kết quả tính được)
        profile.setTargetCalories(round(targetCalories));
        // Tỉ lệ mặc định: 30% Protein, 50% Carbs, 20% Fat
        profile.setTargetProtein(round((targetCalories * 0.3) / 4));
        profile.setTargetCarbs(round((targetCalories * 0.5) / 4));
        profile.setTargetFat(round((targetCalories * 0.2) / 9));

        return profileRepo.save(profile);
    }
}