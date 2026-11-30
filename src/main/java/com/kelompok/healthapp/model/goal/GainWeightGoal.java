package com.kelompok.healthapp.model.goal;

public class GainWeightGoal extends Goal {
    private static final double CALORIE_SURPLUS = 500;

    public GainWeightGoal(double targetWeightKg) {
        super(targetWeightKg);
    }

    @Override
    public double getTargetCalories(double tdee) {
        return tdee + CALORIE_SURPLUS;
    }

    @Override
    public String getDescription() {
        return "Menaikkan berat badan";
    }
}