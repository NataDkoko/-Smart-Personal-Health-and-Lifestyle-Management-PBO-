package com.kelompok.healthapp.model.goal;

public class LoseWeightGoal extends Goal {
    private static final double CALORIE_DEFICIT = 500;

    public LoseWeightGoal(double targetWeightKg) {
        super(targetWeightKg);
    }

    @Override
    public double getTargetCalories(double tdee) {
        return tdee - CALORIE_DEFICIT;
    }

    @Override
    public String getDescription() {
        return "Menurunkan berat badan";
    }
}