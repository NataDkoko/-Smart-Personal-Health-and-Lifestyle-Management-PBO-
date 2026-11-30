package com.kelompok.healthapp.service;

import com.kelompok.healthapp.exception.InvalidInputException;
import com.kelompok.healthapp.model.ActivityLevel;
import com.kelompok.healthapp.model.BmiCategory;
import com.kelompok.healthapp.model.Gender;

public class MifflinStJeorCalculator implements CalorieCalculator {

    @Override
    public double calculateBmr(double weightKg, double heightCm, int age, Gender gender) {
        if (weightKg <= 0 || heightCm <= 0 || age <= 0) {
            throw new InvalidInputException("Berat, tinggi, dan umur harus lebih dari 0");
        }
        double base = 10 * weightKg + 6.25 * heightCm - 5 * age;
        return gender == Gender.MALE ? base + 5 : base - 161;
    }

    @Override
    public double calculateTdee(double bmr, ActivityLevel level) {
        return bmr * level.getMultiplier();
    }

    @Override
    public double calculateBmi(double weightKg, double heightCm) {
        if (weightKg <= 0 || heightCm <= 0) {
            throw new InvalidInputException("Berat dan tinggi harus lebih dari 0");
        }
        double heightM = heightCm / 100.0;
        return weightKg / (heightM * heightM);
    }

    @Override
    public BmiCategory getBmiCategory(double bmi) {
        if (bmi < 18.5) return BmiCategory.UNDERWEIGHT;
        if (bmi < 25)   return BmiCategory.NORMAL;
        if (bmi < 30)   return BmiCategory.OVERWEIGHT;
        return BmiCategory.OBESE;
    }
}