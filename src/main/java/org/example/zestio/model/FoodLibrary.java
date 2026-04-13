package org.example.zestio.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Entity
@Table(name = "food_library", indexes = @Index(columnList = "name"))
@Data
@NoArgsConstructor
@AllArgsConstructor
public class FoodLibrary {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private Double calories; // kcal

    private Double protein = 0.0;
    private Double carbs = 0.0;
    private Double fat = 0.0;

    @Column(length = 20)
    private String unit = "100g"; // Đơn vị chuẩn để tính toán
}