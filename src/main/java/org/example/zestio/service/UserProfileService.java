package org.example.zestio.service;

import org.example.zestio.model.UserProfile;
import org.springframework.stereotype.Service;

@Service
public class UserProfileService {

    public void calculateAndSetTargets(UserProfile profile) {
        // 1. Tính BMR theo công thức Mifflin-St Jeor
        double bmr;
        int age = profile.getAge();
        if ("Male".equalsIgnoreCase(profile.getGender())) {
            bmr = (10 * profile.getWeight()) + (6.25 * profile.getHeight()) - (5 * age) + 5;
        } else {
            bmr = (10 * profile.getWeight()) + (6.25 * profile.getHeight()) - (5 * age) - 161;
        }

        // 2. Tính TDEE dựa trên Activity Level
        double multiplier = switch (profile.getActivityLevel()) {
            case "SEDENTARY" -> 1.2;
            case "LIGHTLY_ACTIVE" -> 1.375;
            case "MODERATELY_ACTIVE" -> 1.55;
            case "VERY_ACTIVE" -> 1.725;
            default -> 1.2;
        };
        double tdee = bmr * multiplier;

        // 3. Điều chỉnh Calo theo Goal (Mục tiêu)
        double targetCal = switch (profile.getGoal()) {
            case "LOSE_WEIGHT" -> tdee - 500;
            case "GAIN_WEIGHT" -> tdee + 400;
            default -> tdee; // MAINTAIN
        };
        profile.setTargetCalories(targetCal);

        // 4. Tính toán Macro (Tỉ lệ chuẩn: Protein 30%, Fat 25%, Carbs 45%)
        // 1g Protein = 4 kcal, 1g Carbs = 4 kcal, 1g Fat = 9 kcal
        profile.setTargetProtein((targetCal * 0.30) / 4);
        profile.setTargetFat((targetCal * 0.25) / 9);
        profile.setTargetCarbs((targetCal * 0.45) / 4);
    }
}
