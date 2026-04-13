package org.example.zestio.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class DailySummaryDTO {
    private double targetCalories;
    private double consumedCalories;
    private double remainingCalories;

    // Các chỉ số Macro
    private double totalProtein;
    private double totalCarbs;
    private double totalFat;
}
