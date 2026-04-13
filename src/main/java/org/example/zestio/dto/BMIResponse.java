package org.example.zestio.dto;

public class BMIResponse {
    private double bmi;
    private String category;

    public BMIResponse(double bmi, String category) {
        this.bmi = bmi;
        this.category = category;
    }

    public double getBmi() {
        return bmi;
    }

    public String getCategory() {
        return category;
    }
}
