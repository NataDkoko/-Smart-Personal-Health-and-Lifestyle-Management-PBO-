package com.kelompok.healthapp.model;

public enum BmiCategory {
    UNDERWEIGHT("Kurus"),
    NORMAL("Normal"),
    OVERWEIGHT("Berat badan berlebih"),
    OBESE("Obesitas");

    private final String label;

    BmiCategory(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}