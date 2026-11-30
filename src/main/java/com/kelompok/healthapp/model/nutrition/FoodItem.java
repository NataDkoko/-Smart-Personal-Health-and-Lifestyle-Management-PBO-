package com.kelompok.healthapp.model.nutrition;

import com.kelompok.healthapp.exception.InvalidInputException;

public class FoodItem {

    private String name;
    private double caloriesPerPortion;
    private double portions;

    public FoodItem(String name, double caloriesPerPortion, double portions) {
        if (name == null || name.isBlank()) {
            throw new InvalidInputException("Nama makanan tidak boleh kosong");
        }
        if (caloriesPerPortion < 0) {
            throw new InvalidInputException("Kalori per porsi tidak boleh negatif");
        }
        if (portions <= 0) {
            throw new InvalidInputException("Porsi harus lebih dari 0");
        }
        this.name = name;
        this.caloriesPerPortion = caloriesPerPortion;
        this.portions = portions;
    }

    public double getTotalCalories() {
        return caloriesPerPortion * portions;
    }

    public String getName() { return name; }
    public double getCaloriesPerPortion() { return caloriesPerPortion; }
    public double getPortions() { return portions; }
}