package org.example.zestio.model;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Entity
@Table(name = "meal_logs")
@Data
public class MealLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    @ManyToOne
    @JoinColumn(name = "food_id")
    private FoodLibrary food;

    private Double quantity; // Số lượng phần ăn

    // --- NÊN THÊM CÁC TRƯỜNG NÀY ---
    private Double calories; // Tính bằng: food.calories * quantity
    private Double protein;
    private Double carbs;
    private Double fat;

    private String mealTime;
    private LocalDateTime createdAt = LocalDateTime.now();
}