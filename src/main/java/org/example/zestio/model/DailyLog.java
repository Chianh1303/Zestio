package org.example.zestio.model;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDate;

@Entity
@Table(name = "daily_logs")
@Data
public class DailyLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne
    @JoinColumn(name = "food_id", nullable = false)
    private FoodLibrary food;

    private Double quantity; // Số lượng (ví dụ: 1.5 bát, 2.0 lạng)
    private Double totalCalories; // = food.calories * quantity
    private LocalDate logDate;

    @PrePersist
    @PreUpdate // Thêm cái này để khi sửa số lượng, Calo tự cập nhật theo
    public void calculateTotalCalories() {
        if (this.logDate == null) this.logDate = LocalDate.now();
        if (this.food != null && this.quantity != null) {
            this.totalCalories = this.food.getCalories() * this.quantity;
        }
    }
}
