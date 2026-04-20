package org.example.zestio.dto;


import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class DailySummaryResponse {
    private Double targetCalories;
    private Double consumedCalories;
    private Double remainingCalories;
    private Double totalProtein;
    private Double totalCarbs;
    private Double totalFat;
}
