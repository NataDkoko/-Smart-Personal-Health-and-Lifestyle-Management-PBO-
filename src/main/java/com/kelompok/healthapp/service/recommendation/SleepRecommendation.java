package com.kelompok.healthapp.service.recommendation;

import com.kelompok.healthapp.service.DailySummary;

import java.util.Optional;

public class SleepRecommendation implements Recommendation {

    private static final double MIN_HOURS = 7;
    private static final double MAX_HOURS = 9;

    @Override
    public int getPriority() {
        return 3;
    }

    @Override
    public Optional<String> generate(DailySummary s) {
        double h = s.getSleepHours();
        if (h <= 0) {
            return Optional.of("Belum ada data tidur hari ini. Catat jam tidur dan bangunmu.");
        }
        if (h < MIN_HOURS) {
            return Optional.of(String.format(
                    "Tidurmu %.1f jam (Kurang). Usahakan tidur 7-9 jam dan tidur lebih awal malam ini.", h));
        }
        if (h > MAX_HOURS) {
            return Optional.of(String.format(
                    "Tidurmu %.1f jam, lebih dari ideal. Jaga jam tidur 7-9 jam agar tetap segar.", h));
        }
        return Optional.empty();
    }
}