package com.kelompok.healthapp.model.goal;

public class MaintainWeightGoal extends Goal {

    public MaintainWeightGoal(double targetWeightKg) {
        super(targetWeightKg);
    }

    @Override
    public double getTargetCalories(double tdee) {
        return tdee;
    }

    @Override
    public String getDescription() {
        return "Menjaga berat badan";
    }
}