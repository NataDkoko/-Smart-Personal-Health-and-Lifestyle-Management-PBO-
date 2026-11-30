package com.kelompok.healthapp.model.activity;

import java.time.LocalDate;

public class CardioActivity extends Activity {

    private static final double MET = 7.0;

    public CardioActivity(String name, int durationMinutes) {
        super(name, durationMinutes);
    }

    public CardioActivity(String name, int durationMinutes, LocalDate date) {
        super(name, durationMinutes, date);
    }

    @Override
    public double calculateCaloriesBurned(double weightKg) {
        return hitungKalori(MET, weightKg);
    }
}