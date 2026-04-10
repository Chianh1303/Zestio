package org.example.zestio.model;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "food_library")
@Data
public class FoodLibrary {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private Double calories;
    private Double protein;
    private Double carbs;
    private Double fat;
}
