package com.kelompok.healthapp.service.recommendation;

import com.kelompok.healthapp.service.DailySummary;

import java.util.Optional;

public class ActivityRecommendation implements Recommendation {

    private static final double MIN_BURNED = 150;

    @Override
    public int getPriority() {
        return 4;
    }

    @Override
    public Optional<String> generate(DailySummary s) {
        double burned = s.getCaloriesBurned();
        if (burned <= 0) {
            return Optional.of("Belum ada aktivitas fisik hari ini. Coba jalan cepat atau jogging 30 menit.");
        }
        if (burned < MIN_BURNED) {
            return Optional.of(String.format(
                    "Kalori terbakar baru %.0f kkal. Tambah durasi aktivitas agar lebih aktif.", burned));
        }
        return Optional.empty();
    }
}