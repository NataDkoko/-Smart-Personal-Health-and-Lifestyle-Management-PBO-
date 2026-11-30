package com.kelompok.healthapp.ui;

import com.kelompok.healthapp.exception.GoalNotSetException;
import com.kelompok.healthapp.model.User;
import com.kelompok.healthapp.service.DailySummary;
import com.kelompok.healthapp.service.DailySummaryService;
import com.kelompok.healthapp.service.recommendation.RecommendationEngine;

import java.time.LocalDate;
import java.util.List;

public class DashboardMenu {

    private final DailySummaryService summaryService;
    private final RecommendationEngine engine;

    public DashboardMenu(DailySummaryService summaryService, RecommendationEngine engine) {
        this.summaryService = summaryService;
        this.engine = engine;
    }

    public void showSummary(User user) {
        DailySummary s = summaryService.summarize(user, LocalDate.now());
        System.out.println("=== RINGKASAN HARIAN " + s.getDate() + " (" + user.getName() + ") ===");
        System.out.printf("Kalori masuk     : %.0f kkal%n", s.getCaloriesIn());
        System.out.printf("Kalori terbakar  : %.0f kkal%n", s.getCaloriesBurned());
        System.out.printf("Kalori bersih    : %.0f kkal%n", s.getNetCalories());
        System.out.printf("Target kalori    : %.0f kkal%s%n", s.getCalorieTarget(),
                s.hasGoal() ? "" : " (TDEE, target belum diset)");
        System.out.printf("Air minum        : %d / %.0f ml (%.0f%%)%n",
                s.getWaterMl(), s.getWaterTargetMl(), s.getWaterPercent());
        System.out.printf("Tidur            : %.1f jam%n", s.getSleepHours());
    }

    public void showRecommendations(User user) {
        try {
            List<String> tips = engine.generate(user, LocalDate.now());
            System.out.println("=== REKOMENDASI UNTUK " + user.getName() + " ===");
            if (tips.isEmpty()) {
                System.out.println("Semua target hari ini sudah baik. Pertahankan!");
                return;
            }
            for (int i = 0; i < tips.size(); i++) {
                System.out.println((i + 1) + ". " + tips.get(i));
            }
        } catch (GoalNotSetException e) {
            System.out.println("Tetapkan target dulu (menu 4) sebelum melihat rekomendasi.");
        }
    }
}