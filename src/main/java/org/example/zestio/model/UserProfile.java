package org.example.zestio.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.persistence.*;
import lombok.Data;
import jakarta.persistence.Id;
import java.time.LocalDate;

@Entity
@Table(name = "user_profiles")
@Data
public class UserProfile {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "user_id", referencedColumnName = "id")
    private User user;

    private String fullName;
    private String gender; // "Male" hoặc "Female"
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate dateOfBirth;
    private Double height; // cm
    private Double weight; // kg

    // Ví dụ: LOSE_WEIGHT, MAINTAIN, GAIN_WEIGHT
    private String goal;

    // Ví dụ: SEDENTARY, LIGHTLY_ACTIVE, MODERATELY_ACTIVE, VERY_ACTIVE
    private String activityLevel;

    // Các cột mục tiêu để trả về cho Frontend hiển thị
    private Double targetCalories;
    private Double targetProtein;
    private Double targetCarbs;
    private Double targetFat;

    // Helper method để tính tuổi từ dateOfBirth
    public int getAge() {
        return java.time.Period.between(this.dateOfBirth, LocalDate.now()).getYears();
    }
}