package com.kelompok.healthapp.model.activity;

import java.time.LocalDate;

public class StrengthActivity extends Activity {
    private static final double MET = 5.0;   // latihan beban intensitas sedang

    public StrengthActivity(String name, int durationMinutes) {
        super(name, durationMinutes);
    }

    public StrengthActivity(String name, int durationMinutes, LocalDate date) {
        super(name, durationMinutes, date);
    }

    @Override
    public double calculateCaloriesBurned(double weightKg) {
        return hitungKalori(MET, weightKg);
    }
}