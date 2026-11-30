package com.kelompok.healthapp.service.recommendation;

import com.kelompok.healthapp.service.DailySummary;

import java.util.Optional;

public class CalorieRecommendation implements Recommendation {

    @Override
    public int getPriority() {
        return 1;
    }

    @Override
    public Optional<String> generate(DailySummary s) {
        if (s.getCaloriesIn() <= 0) {
            return Optional.of("Belum ada makanan tercatat hari ini. Catat makananmu agar kalori bisa dipantau.");
        }
        double target = s.getCalorieTarget();
        double diff = s.getCaloriesIn() - target;
        String goalText = s.hasGoal() ? " (target: " + s.getGoal().getDescription() + ")" : "";

        if (diff > target * 0.10) {
            return Optional.of(String.format(
                    "Kalori masuk melebihi target sekitar %.0f kkal%s. Kurangi porsi atau camilan manis.",
                    diff, goalText));
        }
        if (diff < -target * 0.20) {
            return Optional.of(String.format(
                    "Kalori masuk masih kurang sekitar %.0f kkal dari target%s. Tambahkan makanan bergizi.",
                    -diff, goalText));
        }
        return Optional.empty();
    }
}