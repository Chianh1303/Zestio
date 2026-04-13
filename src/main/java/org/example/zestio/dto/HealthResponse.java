package org.example.zestio.dto;

public class HealthResponse {
    private double bmi;
    private double bmr;
    private double tdee;
    private String category;

    public HealthResponse(double bmi, double bmr, double tdee, String category) {
        this.bmi = bmi;
        this.bmr = bmr;
        this.tdee = tdee;
        this.category = category;
    }

    public double getBmi() { return bmi; }
    public double getBmr() { return bmr; }
    public double getTdee() { return tdee; }
    public String getCategory() { return category; }
}
