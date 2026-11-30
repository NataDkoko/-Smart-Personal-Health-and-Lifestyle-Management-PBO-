package com.kelompok.healthapp.model.goal;

import com.kelompok.healthapp.util.ValidationUtil;

public abstract class Goal {
    private double targetWeightKg;

    protected Goal(double targetWeightKg) {
        setTargetWeightKg(targetWeightKg);
    }

    public double getTargetWeightKg() {
        return targetWeightKg;
    }

    public void setTargetWeightKg(double targetWeightKg) {
        this.targetWeightKg = ValidationUtil.requirePositive(targetWeightKg, "Target berat badan");
    }

    /** Kalori harian yang disarankan, tergantung jenis target (polymorphism). */
    public abstract double getTargetCalories(double tdee);

    public abstract String getDescription();
}