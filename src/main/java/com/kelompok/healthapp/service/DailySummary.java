package com.kelompok.healthapp.service;

import com.kelompok.healthapp.model.goal.Goal;

import java.time.LocalDate;

public class DailySummary {

    private final LocalDate date;
    private final double caloriesIn;
    private final double caloriesBurned;
    private final double calorieTarget;
    private final int waterMl;
    private final double waterTargetMl;
    private final double waterPercent;
    private final double sleepHours;
    private final Goal goal; // boleh null kalau target belum diset

    public DailySummary(LocalDate date, double caloriesIn, double caloriesBurned,
                        double calorieTarget, int waterMl, double waterTargetMl,
                        double waterPercent, double sleepHours, Goal goal) {
        this.date = date;
        this.caloriesIn = caloriesIn;
        this.caloriesBurned = caloriesBurned;
        this.calorieTarget = calorieTarget;
        this.waterMl = waterMl;
        this.waterTargetMl = waterTargetMl;
        this.waterPercent = waterPercent;
        this.sleepHours = sleepHours;
        this.goal = goal;
    }

    public LocalDate getDate() { return date; }
    public double getCaloriesIn() { return caloriesIn; }
    public double getCaloriesBurned() { return caloriesBurned; }
    public double getCalorieTarget() { return calorieTarget; }
    public int getWaterMl() { return waterMl; }
    public double getWaterTargetMl() { return waterTargetMl; }
    public double getWaterPercent() { return waterPercent; }
    public double getSleepHours() { return sleepHours; }
    public Goal getGoal() { return goal; }
    public boolean hasGoal() { return goal != null; }

    public double getNetCalories() {
        return caloriesIn - caloriesBurned;
    }
}