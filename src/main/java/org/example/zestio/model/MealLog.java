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

    private Double quantity;
    private String mealTime; // Sáng, Trưa, Chiều
    private LocalDateTime createdAt = LocalDateTime.now();
}
