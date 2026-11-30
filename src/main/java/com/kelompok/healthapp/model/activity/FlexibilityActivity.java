package com.kelompok.healthapp.model.activity;

import java.time.LocalDate;

public class FlexibilityActivity extends Activity {
    private static final double MET = 2.5;   // yoga, peregangan

    public FlexibilityActivity(String name, int durationMinutes) {
        super(name, durationMinutes);
    }

    public FlexibilityActivity(String name, int durationMinutes, LocalDate date) {
        super(name, durationMinutes, date);
    }

    @Override
    public double calculateCaloriesBurned(double weightKg) {
        return hitungKalori(MET, weightKg);
    }
}