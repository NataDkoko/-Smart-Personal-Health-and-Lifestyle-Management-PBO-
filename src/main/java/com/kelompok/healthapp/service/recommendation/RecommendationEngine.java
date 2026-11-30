package com.kelompok.healthapp.service.recommendation;

import com.kelompok.healthapp.model.User;
import com.kelompok.healthapp.service.DailySummary;
import com.kelompok.healthapp.service.DailySummaryService;
import com.kelompok.healthapp.service.GoalService;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

public class RecommendationEngine {

    private final GoalService goalService;
    private final DailySummaryService summaryService;
    private final List<Recommendation> rules = new ArrayList<>();

    public RecommendationEngine(GoalService goalService, DailySummaryService summaryService) {
        this.goalService = goalService;
        this.summaryService = summaryService;
        rules.add(new CalorieRecommendation());
        rules.add(new HydrationRecommendation());
        rules.add(new SleepRecommendation());
        rules.add(new ActivityRecommendation());
    }

    // Untuk user: wajib sudah punya target (T12)
    public List<String> generate(User user, LocalDate date) {
        goalService.getGoal(user); // melempar GoalNotSetException kalau belum ada
        return generate(summaryService.summarize(user, date));
    }

    // Untuk ringkasan yang sudah jadi (memudahkan unit test)
    public List<String> generate(DailySummary summary) {
        return rules.stream()
                .sorted(Comparator.comparingInt(Recommendation::getPriority))
                .map(r -> r.generate(summary))
                .flatMap(Optional::stream)
                .toList();
    }
}