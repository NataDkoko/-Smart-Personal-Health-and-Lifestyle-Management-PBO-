package com.kelompok.healthapp.service.recommendation;

import com.kelompok.healthapp.service.DailySummary;

import java.util.Optional;

public class HydrationRecommendation implements Recommendation {

    @Override
    public int getPriority() {
        return 2;
    }

    @Override
    public Optional<String> generate(DailySummary s) {
        if (s.getWaterPercent() >= 100) {
            return Optional.empty();
        }
        double remaining = s.getWaterTargetMl() - s.getWaterMl();
        if (s.getWaterMl() == 0) {
            return Optional.of(String.format(
                    "Kamu belum minum hari ini. Target %.0f ml, mulai dengan satu gelas air.",
                    s.getWaterTargetMl()));
        }
        return Optional.of(String.format(
                "Air minum baru %.0f%% dari target. Tambah sekitar %.0f ml lagi.",
                s.getWaterPercent(), remaining));
    }
}