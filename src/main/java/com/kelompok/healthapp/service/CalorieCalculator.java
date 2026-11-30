package com.kelompok.healthapp.service;

import com.kelompok.healthapp.model.ActivityLevel;
import com.kelompok.healthapp.model.BmiCategory;
import com.kelompok.healthapp.model.Gender;

public interface CalorieCalculator {
    double calculateBmr(double weightKg, double heightCm, int age, Gender gender);

    double calculateTdee(double bmr, ActivityLevel level);

    double calculateBmi(double weightKg, double heightCm);

    BmiCategory getBmiCategory(double bmi);
}